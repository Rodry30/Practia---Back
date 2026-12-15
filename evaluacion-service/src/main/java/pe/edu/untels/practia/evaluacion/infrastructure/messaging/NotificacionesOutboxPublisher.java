package pe.edu.untels.practia.evaluacion.infrastructure.messaging;
import java.util.*;import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Component;import org.springframework.scheduling.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.transaction.PlatformTransactionManager;import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.amqp.rabbit.core.RabbitTemplate;import org.springframework.amqp.rabbit.connection.CorrelationData;import org.springframework.amqp.core.*;
import org.slf4j.Logger;import org.slf4j.LoggerFactory;import tools.jackson.databind.json.JsonMapper;
@Component @EnableScheduling public class NotificacionesOutboxPublisher {
 private final JdbcTemplate jdbc;private final RabbitTemplate rabbit;private final TransactionTemplate tx;private final JsonMapper json=new JsonMapper();
 private static final Logger log=LoggerFactory.getLogger(NotificacionesOutboxPublisher.class);
 public NotificacionesOutboxPublisher(JdbcTemplate j,RabbitTemplate r,PlatformTransactionManager m){jdbc=j;rabbit=r;tx=new TransactionTemplate(m);}
 record Evento(UUID id,UUID agregado,String tipo,String payload,java.time.Instant fecha){}
 public record Sobre(UUID eventoId,String tipo,UUID escuela,java.time.Instant fecha,List<PlanAvisos.Aviso> avisos){}
 private UUID uuid(Object v){return v==null?null:UUID.fromString(v.toString());}
 private PlanAvisos.Datos datos(Evento e){
  var r=jdbc.queryForMap("SELECT escuela_id,estudiante_id,docente_id,id,expediente_id FROM informe WHERE id=?",e.agregado());var p=json.readTree(e.payload());return new PlanAvisos.Datos(uuid(r.get("escuela_id")),uuid(r.get("estudiante_id")),uuid(r.get("docente_id")),uuid(r.get("id")),uuid(r.get("expediente_id")),null,p.hasNonNull("remitenteId")?UUID.fromString(p.path("remitenteId").asText()):null);
 }
 @Scheduled(fixedDelayString="${practia.notifications.publish-delay-ms:1000}") public void publicar(){
  try{tx.executeWithoutResult(status->{
   var rows=jdbc.query("SELECT id,aggregate_id,event_type,payload::text,creado_en FROM outbox_event WHERE publicado_en IS NULL AND creado_en>=(SELECT habilitado_en FROM notificaciones_inicio WHERE id=1) ORDER BY creado_en,id FOR UPDATE SKIP LOCKED LIMIT 1",(r,n)->new Evento(r.getObject(1,UUID.class),r.getObject(2,UUID.class),r.getString(3),r.getString(4),r.getTimestamp(5).toInstant()));
   if(rows.isEmpty())return;var e=rows.getFirst();var contexto=datos(e);var avisos=PlanAvisos.crear(e.tipo(),contexto);
   if(!avisos.isEmpty()){
    var correlation=new CorrelationData(e.id().toString());
    var message=MessageBuilder.withBody(json.writeValueAsBytes(new Sobre(e.id(),e.tipo(),contexto.escuela(),e.fecha(),avisos))).setContentType("application/json").setDeliveryMode(MessageDeliveryMode.PERSISTENT).setMessageId(e.id().toString()).build();
    rabbit.setMandatory(true);rabbit.send("practia.events","notificaciones.v1",message,correlation);
    try{if(!correlation.getFuture().get(5,TimeUnit.SECONDS).isAck()||correlation.getReturned()!=null)throw new IllegalStateException("PUBLICACION_NO_CONFIRMADA");}catch(Exception ex){throw new IllegalStateException("PUBLICACION_NO_CONFIRMADA");}
   }
   jdbc.update("UPDATE outbox_event SET publicado_en=now() WHERE id=?",e.id());
  });}catch(Exception ex){log.warn("notificaciones_publicacion_pendiente origen=evaluacion codigo={}",ex.getClass().getSimpleName());}
 }
}
