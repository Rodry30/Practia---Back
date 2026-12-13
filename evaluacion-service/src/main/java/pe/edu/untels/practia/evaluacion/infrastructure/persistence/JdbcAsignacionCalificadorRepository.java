package pe.edu.untels.practia.evaluacion.infrastructure.persistence;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import pe.edu.untels.practia.evaluacion.domain.model.AsignacionCalificador;
import pe.edu.untels.practia.evaluacion.domain.repository.AsignacionCalificadorRepository;
@Repository public class JdbcAsignacionCalificadorRepository implements AsignacionCalificadorRepository {
 private final JdbcTemplate jdbc;public JdbcAsignacionCalificadorRepository(JdbcTemplate jdbc){this.jdbc=jdbc;}
 public Optional<AsignacionCalificador> buscar(UUID id,UUID escuela){return jdbc.query("SELECT a.*,i.estudiante_id FROM asignacion_calificador a JOIN informe i ON i.id=a.informe_id WHERE a.expediente_id=? AND a.escuela_id=?",(r,n)->new AsignacionCalificador(r.getObject("id",UUID.class),r.getObject("informe_id",UUID.class),id,r.getObject("estudiante_id",UUID.class),escuela,r.getObject("docente_id",UUID.class),r.getString("docente_nombre"),r.getObject("comision_id",UUID.class),r.getObject("derivacion_id",UUID.class),r.getInt("version_expediente"),r.getTimestamp("creado_en").toInstant(),r.getString("huella")),id,escuela).stream().findFirst();}
 public void bloquear(UUID id,UUID escuela){jdbc.query("SELECT pg_advisory_xact_lock(hashtextextended(?,0))",rs->{return null;},escuela+":"+id);}
 public void guardar(AsignacionCalificador a){
  jdbc.update("INSERT INTO informe(id,expediente_id,estudiante_id,docente_id,escuela_id,estado,creado_en) VALUES(?,?,?,?,?,'DOCENTE_ASIGNADO',?)",a.informeId(),a.expedienteId(),a.estudianteId(),a.docenteId(),a.escuelaId(),java.sql.Timestamp.from(a.creadoEn()));
  jdbc.update("INSERT INTO asignacion_calificador(id,informe_id,expediente_id,escuela_id,docente_id,docente_nombre,comision_id,derivacion_id,version_expediente,creado_en,huella) VALUES(?,?,?,?,?,?,?,?,?,?,?)",a.id(),a.informeId(),a.expedienteId(),a.escuelaId(),a.docenteId(),a.docenteNombre(),a.comisionId(),a.derivacionId(),a.versionExpediente(),java.sql.Timestamp.from(a.creadoEn()),a.huella());
  jdbc.update("INSERT INTO historial_informe(id,informe_id,estado_nuevo,actor_id,creado_en) VALUES(?,?,'DOCENTE_ASIGNADO',?,?)",UUID.randomUUID(),a.informeId(),a.comisionId(),java.sql.Timestamp.from(a.creadoEn()));
  jdbc.update("INSERT INTO outbox_event(id,aggregate_id,event_type,payload) VALUES(?,?,?,jsonb_build_object('version',1,'informeId',?::text,'expedienteId',?::text,'docenteId',?::text,'escuelaId',?::text))",UUID.randomUUID(),a.informeId(),"DocenteCalificadorAsignado",a.informeId().toString(),a.expedienteId().toString(),a.docenteId().toString(),a.escuelaId().toString());
 }
}
