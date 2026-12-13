package pe.edu.untels.practia.evaluacion.infrastructure.persistence;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import pe.edu.untels.practia.evaluacion.domain.model.FormalizacionObservaciones;
import pe.edu.untels.practia.evaluacion.domain.repository.FormalizacionObservacionesRepository;
import pe.edu.untels.practia.evaluacion.application.usecase.AsignacionException;
@Repository public class JdbcFormalizacionObservacionesRepository implements FormalizacionObservacionesRepository {
 private final JdbcTemplate jdbc;public JdbcFormalizacionObservacionesRepository(JdbcTemplate j){jdbc=j;}
 public Optional<FormalizacionObservaciones> buscar(UUID revision,UUID escuela){return jdbc.query("SELECT f.*,i.expediente_id FROM formalizacion_observaciones f JOIN informe i ON i.id=f.informe_id WHERE f.revision_id=? AND f.escuela_id=?",(r,n)->new FormalizacionObservaciones(r.getObject("id",UUID.class),revision,r.getObject("version_id",UUID.class),r.getObject("informe_id",UUID.class),r.getObject("expediente_id",UUID.class),escuela,r.getObject("comision_id",UUID.class),r.getTimestamp("formalizada_en").toInstant(),r.getString("observacion_comision"),r.getString("observaciones_docente"),r.getString("nombre_pdf"),r.getLong("tamanio"),r.getString("sha256"),r.getString("huella")),revision,escuela).stream().findFirst();}
 public void guardar(FormalizacionObservaciones f){
  int n=jdbc.update("UPDATE informe i SET estado='OBSERVACIONES_FORMALIZADAS' WHERE i.id=? AND i.escuela_id=? AND i.estado='OBSERVADO_DOCENTE' AND EXISTS(SELECT 1 FROM revision r JOIN version_informe v ON v.id=r.version_id WHERE r.id=? AND v.id=? AND v.informe_id=i.id AND r.resultado='OBSERVADO' AND r.firma_declarada)",f.informeId(),f.escuelaId(),f.revisionId(),f.versionId());
  if(n!=1)throw new AsignacionException(409,"ESTADO_CAMBIO","El informe cambió. Actualiza antes de formalizar.");
  jdbc.update("INSERT INTO formalizacion_observaciones(id,revision_id,version_id,informe_id,escuela_id,comision_id,formalizada_en,observacion_comision,observaciones_docente,nombre_pdf,tamanio,sha256,huella) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)",f.id(),f.revisionId(),f.versionId(),f.informeId(),f.escuelaId(),f.comisionId(),java.sql.Timestamp.from(f.formalizadaEn()),f.observacionComision(),f.observacionesDocente(),f.nombrePdf(),f.tamanio(),f.sha256(),f.huella());
  jdbc.update("INSERT INTO historial_informe(id,informe_id,estado_anterior,estado_nuevo,actor_id,creado_en) VALUES(?,?,'OBSERVADO_DOCENTE','OBSERVACIONES_FORMALIZADAS',?,?)",UUID.randomUUID(),f.informeId(),f.comisionId(),java.sql.Timestamp.from(f.formalizadaEn()));
  jdbc.update("INSERT INTO outbox_event(id,aggregate_id,event_type,payload) VALUES(?,?,?,jsonb_build_object('version',1,'informeId',?::text,'expedienteId',?::text,'versionId',?::text,'revisionId',?::text,'formalizacionId',?::text,'escuelaId',?::text))",UUID.randomUUID(),f.informeId(),"ObservacionesFormalizadas",f.informeId().toString(),f.expedienteId().toString(),f.versionId().toString(),f.revisionId().toString(),f.id().toString(),f.escuelaId().toString());
 }
}
