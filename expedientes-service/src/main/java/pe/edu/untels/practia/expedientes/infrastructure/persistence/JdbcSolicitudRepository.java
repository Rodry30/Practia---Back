package pe.edu.untels.practia.expedientes.infrastructure.persistence;
import java.util.*;
import pe.edu.untels.practia.expedientes.infrastructure.config.CatalogoEscuelaProvisioner;
import java.time.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import pe.edu.untels.practia.expedientes.domain.model.SolicitudConstancia;
import pe.edu.untels.practia.expedientes.domain.repository.SolicitudRepository;
@Repository public class JdbcSolicitudRepository implements SolicitudRepository {
 private final JdbcTemplate jdbc;private final CatalogoEscuelaProvisioner escuelas;private final NumeracionEscuela numeracion;public JdbcSolicitudRepository(JdbcTemplate jdbc,CatalogoEscuelaProvisioner escuelas,NumeracionEscuela numeracion){this.jdbc=jdbc;this.escuelas=escuelas;this.numeracion=numeracion;}
 public Optional<SolicitudConstancia.Politica> politica(UUID escuela){escuelas.asegurar(escuela);return jdbc.query("SELECT * FROM politica_presentacion WHERE escuela_id=?",(rs,n)->new SolicitudConstancia.Politica(escuela,rs.getString("version"),rs.getString("fuente"),rs.getBoolean("confirmado_institucionalmente"),Arrays.asList((String[])rs.getArray("tipos_requeridos").getArray())),escuela).stream().findFirst();}
 public void bloquearEnvio(UUID estudiante,UUID escuela,UUID clave){jdbc.query("SELECT pg_advisory_xact_lock(hashtextextended(?,0))",rs->{return null;},estudiante+":"+escuela+":"+clave);}
 public Optional<SolicitudConstancia> porClave(UUID estudiante,UUID escuela,UUID clave){return buscar("SELECT * FROM expediente WHERE estudiante_id=? AND escuela_id=? AND clave_envio=?",estudiante,escuela,clave);}
 public Optional<SolicitudConstancia> propia(UUID id,UUID estudiante,UUID escuela){return buscar("SELECT * FROM expediente WHERE id=? AND estudiante_id=? AND escuela_id=? AND clave_envio IS NOT NULL",id,estudiante,escuela);}
 public Optional<SolicitudConstancia> porEscuela(UUID id,UUID escuela){return buscar("SELECT * FROM expediente WHERE id=? AND escuela_id=? AND clave_envio IS NOT NULL",id,escuela);}
 private Optional<SolicitudConstancia> buscar(String sql,Object... args){return jdbc.query(sql,(rs,n)->map(rs),args).stream().findFirst();}
 private SolicitudConstancia map(ResultSet rs)throws SQLException {
  UUID id=rs.getObject("id",UUID.class);
  var docs=jdbc.query("SELECT * FROM documento_expediente WHERE expediente_id=? ORDER BY tipo",(r,n)->new SolicitudConstancia.Documento(r.getObject("id",UUID.class),r.getString("tipo"),r.getString("nombre_original"),r.getLong("tamanio"),r.getString("sha256"),r.getString("ruta_archivo")),id);
  return new SolicitudConstancia(id,rs.getString("numero"),rs.getObject("estudiante_id",UUID.class),rs.getObject("escuela_id",UUID.class),rs.getString("estado"),rs.getTimestamp("creado_en").toInstant(),rs.getString("asunto"),rs.getString("politica_version"),rs.getObject("clave_envio",UUID.class),rs.getString("huella_envio"),docs);
 }
 public String siguienteNumero(UUID escuela){return numeracion.siguiente(escuela);}

 public void guardar(SolicitudConstancia s){
  jdbc.update("INSERT INTO expediente(id,estudiante_id,escuela_id,estado,creado_en,numero,clave_envio,huella_envio,asunto,politica_version) VALUES(?,?,?,?,?,?,?,?,?,?)",s.id(),s.estudianteId(),s.escuelaId(),s.estado(),java.sql.Timestamp.from(s.presentadoEn()),s.numero(),s.claveEnvio(),s.huella(),s.asunto(),s.politicaVersion());
  for(var d:s.documentos())jdbc.update("INSERT INTO documento_expediente(id,expediente_id,tipo,ruta_archivo,nombre_original,tamanio,sha256) VALUES(?,?,?,?,?,?,?)",d.id(),s.id(),d.tipo(),d.archivoRef(),d.nombre(),d.tamanio(),d.sha256());
  jdbc.update("INSERT INTO historial_expediente(id,expediente_id,estado_nuevo,actor_id,creado_en) VALUES(?,?,?,?,?)",UUID.randomUUID(),s.id(),s.estado(),s.estudianteId(),java.sql.Timestamp.from(s.presentadoEn()));
  jdbc.update("INSERT INTO outbox_event(id,aggregate_id,event_type,payload) VALUES(?,?,?,jsonb_build_object('version',1,'expedienteId',?::text,'estudianteId',?::text,'escuelaId',?::text,'estado','PRESENTADO'))",UUID.randomUUID(),s.id(),"SolicitudConstanciaPresentada",s.id().toString(),s.estudianteId().toString(),s.escuelaId().toString());
 }
}
