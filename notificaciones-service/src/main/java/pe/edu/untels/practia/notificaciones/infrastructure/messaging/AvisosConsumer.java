package pe.edu.untels.practia.notificaciones.infrastructure.messaging;
import java.util.*;import java.time.Instant;import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Component;import org.springframework.amqp.rabbit.annotation.RabbitListener;import org.springframework.amqp.core.Message;
import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.transaction.PlatformTransactionManager;import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.json.JsonMapper;
@Component public class AvisosConsumer {
 private final JdbcTemplate jdbc;private final TransactionTemplate tx;private final JsonMapper json=new JsonMapper();
 public AvisosConsumer(JdbcTemplate j,PlatformTransactionManager m){jdbc=j;tx=new TransactionTemplate(m);}
 public record Aviso(String rol,UUID destinatario,String titulo,String contenido,String destino){}
 public record Sobre(UUID eventoId,String tipo,UUID escuela,Instant fecha,List<Aviso> avisos){}
 public static void validar(Sobre s){
  if(s==null||s.eventoId()==null||s.escuela()==null||s.fecha()==null||s.tipo()==null||s.tipo().length()>150||s.avisos()==null||s.avisos().size()>10)throw new IllegalArgumentException("EVENTO_INVALIDO");
  for(var a:s.avisos()){
   String prefijo=switch(a.rol()){case "ESTUDIANTE"->"/(?:mis-solicitudes|mis-observaciones|constancias|chat)";case "DOCENTE"->"/(?:docente/informes|chat)";case "SECRETARIA"->"/secretaria/(?:expedientes|observaciones|subsanaciones|validaciones|constancias)";case "COMISION"->"/comision/(?:expedientes|subsanaciones|validaciones)";default->throw new IllegalArgumentException("ROL_INVALIDO");};
   if(a.titulo()==null||a.titulo().isBlank()||a.titulo().length()>150||a.contenido()==null||a.contenido().length()>1000||a.destino()==null||!a.destino().matches(prefijo+"(?:/[0-9a-fA-F-]{36})?")||((a.rol().equals("DOCENTE")||a.rol().equals("ESTUDIANTE"))&&a.destinatario()==null))throw new IllegalArgumentException("AVISO_INVALIDO");
  }
 }
 @RabbitListener(queues="practia.notificaciones") public void recibir(Message mensaje){
  if(mensaje.getBody().length>65536)throw new IllegalArgumentException("EVENTO_GRANDE");
  var s=json.readValue(new String(mensaje.getBody(),StandardCharsets.UTF_8),Sobre.class);validar(s);
  tx.executeWithoutResult(t->{if(jdbc.update("INSERT INTO evento_procesado(evento_id) VALUES(?) ON CONFLICT DO NOTHING",s.eventoId())==0)return;
   for(var a:s.avisos())jdbc.update("INSERT INTO aviso_interno(id,evento_id,escuela_id,rol,destinatario_id,tipo,titulo,contenido,destino,creado_en) VALUES(?,?,?,?,?,?,?,?,?,?) ON CONFLICT DO NOTHING",UUID.randomUUID(),s.eventoId(),s.escuela(),a.rol(),a.destinatario(),s.tipo(),a.titulo(),a.contenido(),a.destino(),java.sql.Timestamp.from(s.fecha()));
  });
 }
}
