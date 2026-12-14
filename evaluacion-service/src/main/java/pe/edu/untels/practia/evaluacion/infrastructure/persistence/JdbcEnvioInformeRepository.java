package pe.edu.untels.practia.evaluacion.infrastructure.persistence;
import java.util.*;
import org.springframework.jdbc.core.*;
import org.springframework.stereotype.Repository;
import pe.edu.untels.practia.evaluacion.domain.model.EnvioInforme;
import pe.edu.untels.practia.evaluacion.domain.repository.EnvioInformeRepository;
import pe.edu.untels.practia.evaluacion.application.usecase.AsignacionException;
@Repository public class JdbcEnvioInformeRepository implements EnvioInformeRepository {
 private final JdbcTemplate jdbc;public JdbcEnvioInformeRepository(JdbcTemplate j){jdbc=j;}
 private static final String SELECT="SELECT e.*,i.expediente_id,i.escuela_id,i.docente_id,i.estado,v.nombre_original,v.tamanio,v.sha256,v.ruta_archivo,v.numero FROM envio_informe e JOIN informe i ON i.id=e.informe_id JOIN version_informe v ON v.id=e.version_id ";
 private final RowMapper<EnvioInforme> mapper=(r,n)->new EnvioInforme(r.getObject("id",UUID.class),r.getObject("informe_id",UUID.class),r.getObject("expediente_id",UUID.class),r.getObject("escuela_id",UUID.class),r.getObject("docente_id",UUID.class),r.getObject("asignacion_id",UUID.class),r.getObject("version_id",UUID.class),r.getObject("documento_origen_id",UUID.class),r.getObject("comision_id",UUID.class),r.getTimestamp("enviado_en").toInstant(),r.getString("nombre_original"),r.getLong("tamanio"),r.getString("sha256"),r.getString("ruta_archivo"),r.getString("estado"),r.getInt("numero"));
 public Optional<EnvioInforme> buscar(UUID exp,UUID escuela){return jdbc.query(SELECT+"WHERE i.expediente_id=? AND i.escuela_id=?",mapper,exp,escuela).stream().findFirst();}
 private static final String ENTREGADO="SELECT e.id,i.expediente_id,i.escuela_id,i.docente_id,i.estado,e.asignacion_id,e.documento_origen_id,v.id AS version_id,v.nombre_original,v.tamanio,v.sha256,v.ruta_archivo,v.numero,coalesce(m.actor_id,e.comision_id) AS comision_id,coalesce(m.remitida_en,e.enviado_en) AS enviado_en,e.informe_id FROM envio_informe e JOIN informe i ON i.id=e.informe_id JOIN LATERAL(SELECT v.* FROM version_informe v WHERE v.informe_id=i.id AND (v.id=e.version_id OR EXISTS(SELECT 1 FROM remision_subsanacion m WHERE m.version_id=v.id AND m.destino='DOCENTE')) ORDER BY v.numero DESC LIMIT 1) v ON true LEFT JOIN remision_subsanacion m ON m.version_id=v.id AND m.destino='DOCENTE' ";
 public Optional<EnvioInforme> buscarEntregado(UUID exp,UUID escuela){return jdbc.query(ENTREGADO+"WHERE i.expediente_id=? AND i.escuela_id=?",mapper,exp,escuela).stream().findFirst();}
 public Optional<EnvioInforme> buscarDocente(UUID informe,UUID docente,UUID escuela){return jdbc.query(ENTREGADO+"WHERE i.id=? AND i.docente_id=? AND i.escuela_id=?",mapper,informe,docente,escuela).stream().findFirst();}
 public List<EnvioInforme> listarDocente(UUID docente,UUID escuela,int limite,int offset){return jdbc.query(ENTREGADO+"WHERE i.docente_id=? AND i.escuela_id=? ORDER BY coalesce(m.remitida_en,e.enviado_en) DESC,e.id LIMIT ? OFFSET ?",mapper,docente,escuela,limite,offset);}
 public void bloquear(UUID exp,UUID escuela){jdbc.query("SELECT pg_advisory_xact_lock(hashtextextended(?,0))",rs->{return null;},escuela+":"+exp);}
 public void guardar(EnvioInforme e){
  int n=jdbc.update("UPDATE informe SET estado='PENDIENTE_REVISION' WHERE id=? AND escuela_id=? AND docente_id=? AND estado='DOCENTE_ASIGNADO'",e.informeId(),e.escuelaId(),e.docenteId());if(n!=1)throw new AsignacionException(409,"INFORME_CAMBIO","El informe cambió. Actualiza antes de enviar.");
  jdbc.update("INSERT INTO version_informe(id,informe_id,numero,ruta_archivo,sha256,creada_en,nombre_original,tamanio) VALUES(?,?,1,?,?,?,?,?)",e.versionId(),e.informeId(),e.ruta(),e.sha256(),java.sql.Timestamp.from(e.enviadoEn()),e.nombre(),e.tamanio());
  jdbc.update("INSERT INTO envio_informe(id,informe_id,version_id,asignacion_id,documento_origen_id,comision_id,enviado_en) VALUES(?,?,?,?,?,?,?)",e.id(),e.informeId(),e.versionId(),e.asignacionId(),e.documentoOrigenId(),e.comisionId(),java.sql.Timestamp.from(e.enviadoEn()));
  jdbc.update("INSERT INTO historial_informe(id,informe_id,estado_anterior,estado_nuevo,actor_id,creado_en) VALUES(?,?,'DOCENTE_ASIGNADO','PENDIENTE_REVISION',?,?)",UUID.randomUUID(),e.informeId(),e.comisionId(),java.sql.Timestamp.from(e.enviadoEn()));
  jdbc.update("INSERT INTO outbox_event(id,aggregate_id,event_type,payload) VALUES(?,?,?,jsonb_build_object('version',1,'informeId',?::text,'expedienteId',?::text,'docenteId',?::text,'versionId',?::text,'escuelaId',?::text))",UUID.randomUUID(),e.informeId(),"InformeDerivadoAlDocente",e.informeId().toString(),e.expedienteId().toString(),e.docenteId().toString(),e.versionId().toString(),e.escuelaId().toString());
 }
}
