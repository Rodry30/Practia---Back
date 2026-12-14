package pe.edu.untels.practia.evaluacion.infrastructure.persistence;
import java.util.*;
import org.springframework.jdbc.core.*;import org.springframework.stereotype.Repository;
import pe.edu.untels.practia.evaluacion.application.port.ChatInformePort;
@Repository
public class JdbcChatInformeAdapter implements ChatInformePort {
 private final JdbcTemplate jdbc;public JdbcChatInformeAdapter(JdbcTemplate j){jdbc=j;}
 private static final String BASE="SELECT i.*,a.docente_nombre,v.nombre_original FROM informe i JOIN asignacion_calificador a ON a.informe_id=i.id AND a.docente_id=i.docente_id JOIN envio_informe e ON e.informe_id=i.id JOIN version_informe v ON v.id=e.version_id ";
 private final RowMapper<Informe> informe=(r,n)->new Informe(r.getObject("id",UUID.class),r.getObject("expediente_id",UUID.class),r.getObject("estudiante_id",UUID.class),r.getObject("docente_id",UUID.class),r.getString("docente_nombre"),r.getString("nombre_original"));
 private String filtro(boolean docente){return "i."+(docente?"docente_id":"estudiante_id")+"=? AND i.escuela_id=?";}
 public Optional<Informe> propio(UUID expediente,UUID actor,UUID escuela,boolean docente){return jdbc.query(BASE+"WHERE i.expediente_id=? AND "+filtro(docente),informe,expediente,actor,escuela).stream().findFirst();}
 public List<Informe> listar(UUID actor,UUID escuela,boolean docente,int limite,int offset){return jdbc.query(BASE+"WHERE "+filtro(docente)+" ORDER BY i.creado_en DESC,i.id DESC LIMIT ? OFFSET ?",informe,actor,escuela,limite,offset);}
 public void bloquear(UUID expediente,UUID escuela){jdbc.query("SELECT pg_advisory_xact_lock(hashtextextended(?,0))",r->{return null;},escuela+":"+expediente);}
 private final RowMapper<Mensaje> mensaje=(r,n)->new Mensaje(r.getObject("id",UUID.class),r.getObject("informe_id",UUID.class),r.getObject("remitente_id",UUID.class),r.getLong("secuencia"),r.getString("contenido"),r.getTimestamp("enviado_en").toInstant());
 public Optional<Mensaje> mensaje(UUID id){return jdbc.query("SELECT m.*,c.informe_id FROM mensaje m JOIN conversacion c ON c.id=m.conversacion_id WHERE m.id=?",mensaje,id).stream().findFirst();}
 public List<Mensaje> mensajes(UUID informe,Long despues,Long antes,int limite){var args=new ArrayList<Object>();args.add(informe);String filtro="";if(despues!=null){filtro=" AND m.secuencia>?";args.add(despues);}if(antes!=null){filtro=" AND m.secuencia<?";args.add(antes);}args.add(limite);return jdbc.query("SELECT m.*,c.informe_id FROM mensaje m JOIN conversacion c ON c.id=m.conversacion_id WHERE c.informe_id=?"+filtro+" ORDER BY m.secuencia "+(despues==null?"DESC":"ASC")+" LIMIT ?",mensaje,args.toArray());}
 public Mensaje guardar(UUID id,Informe informe,UUID remitente,String contenido){
  jdbc.update("INSERT INTO conversacion(id,informe_id) VALUES(?,?) ON CONFLICT(informe_id) DO NOTHING",UUID.randomUUID(),informe.id());
  var m=jdbc.queryForObject("INSERT INTO mensaje(id,conversacion_id,remitente_id,contenido) SELECT ?,id,?,? FROM conversacion WHERE informe_id=? RETURNING id,?::uuid AS informe_id,remitente_id,secuencia,contenido,enviado_en",mensaje,id,remitente,contenido,informe.id(),informe.id());
  jdbc.update("INSERT INTO outbox_event(id,aggregate_id,event_type,payload) VALUES(?,?,?,jsonb_build_object('version',1,'expedienteId',?::text,'mensajeId',?::text,'remitenteId',?::text))",UUID.randomUUID(),informe.id(),"MensajeInformeEnviado",informe.expedienteId().toString(),id.toString(),remitente.toString());return m;
 }
}
