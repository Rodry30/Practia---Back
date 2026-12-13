package pe.edu.untels.practia.expedientes.infrastructure.persistence;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import pe.edu.untels.practia.expedientes.domain.model.DerivacionComision;
import pe.edu.untels.practia.expedientes.domain.repository.DerivacionComisionRepository;
import pe.edu.untels.practia.expedientes.application.usecase.SolicitudException;
@Repository public class JdbcDerivacionComisionRepository implements DerivacionComisionRepository {
 private final JdbcTemplate jdbc;public JdbcDerivacionComisionRepository(JdbcTemplate jdbc){this.jdbc=jdbc;}
 public Optional<DerivacionComision> buscar(UUID id){return jdbc.query("SELECT * FROM derivacion_comision WHERE expediente_id=?",(r,n)->new DerivacionComision(r.getObject("id",UUID.class),id,r.getObject("revision_administrativa_id",UUID.class),r.getObject("escuela_id",UUID.class),r.getObject("secretaria_id",UUID.class),r.getString("observacion"),r.getTimestamp("creado_en").toInstant(),r.getString("huella")),id).stream().findFirst();}
 public List<Resumen> listar(UUID escuela,int limite,int offset){return jdbc.query("SELECT e.id,e.numero,e.asunto,e.estudiante_id,e.estado,e.version,d.creado_en FROM expediente e JOIN derivacion_comision d ON d.expediente_id=e.id AND d.escuela_id=e.escuela_id WHERE e.escuela_id=? ORDER BY d.creado_en DESC,e.id DESC LIMIT ? OFFSET ?",(r,n)->new Resumen(r.getObject("id",UUID.class),r.getString("numero"),r.getString("asunto"),r.getObject("estudiante_id",UUID.class),r.getString("estado"),r.getTimestamp("creado_en").toInstant(),r.getInt("version")),escuela,limite,offset);}
 public void guardar(DerivacionComision d,int version){
  int rows=jdbc.update("UPDATE expediente SET estado='DERIVADO_COMISION',version=version+1 WHERE id=? AND escuela_id=? AND estado='REQUISITOS_CONFORMES' AND version=?",d.expedienteId(),d.escuelaId(),version);
  if(rows!=1)throw new SolicitudException(409,"EXPEDIENTE_CAMBIO","El expediente cambió. Actualiza antes de derivarlo.");
  jdbc.update("INSERT INTO derivacion_comision(id,expediente_id,revision_administrativa_id,escuela_id,secretaria_id,observacion,creado_en,huella) VALUES(?,?,?,?,?,?,?,?)",d.id(),d.expedienteId(),d.revisionAdministrativaId(),d.escuelaId(),d.secretariaId(),d.observacion(),java.sql.Timestamp.from(d.creadoEn()),d.huella());
  jdbc.update("INSERT INTO historial_expediente(id,expediente_id,estado_anterior,estado_nuevo,actor_id,creado_en) VALUES(?,?,'REQUISITOS_CONFORMES','DERIVADO_COMISION',?,?)",UUID.randomUUID(),d.expedienteId(),d.secretariaId(),java.sql.Timestamp.from(d.creadoEn()));
  jdbc.update("INSERT INTO outbox_event(id,aggregate_id,event_type,payload) VALUES(?,?,?,jsonb_build_object('version',1,'expedienteId',?::text,'escuelaId',?::text,'derivacionId',?::text,'revisionAdministrativaId',?::text,'destino','COMISION_PRACTICAS'))",UUID.randomUUID(),d.expedienteId(),"ExpedienteDerivadoComision",d.expedienteId().toString(),d.escuelaId().toString(),d.id().toString(),d.revisionAdministrativaId().toString());
 }
}
