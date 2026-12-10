package pe.edu.untels.practia.notificaciones.infrastructure.messaging;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.*;
@Configuration
public class RabbitTopology {
    @Bean Declarables practiaTopology() {
        var events=new TopicExchange("practia.events",true,false);
        var jobs=new DirectExchange("practia.jobs",true,false);
        var dead=new DirectExchange("practia.dead",true,false);
        var notifications=QueueBuilder.durable("practia.notificaciones").deadLetterExchange("practia.dead").deadLetterRoutingKey("notificaciones").build();
        var ai=QueueBuilder.durable("practia.ia.analisis").deadLetterExchange("practia.dead").deadLetterRoutingKey("ia").build();
        var notificationsDead=QueueBuilder.durable("practia.notificaciones.dlq").build();
        var aiDead=QueueBuilder.durable("practia.ia.analisis.dlq").build();
        return new Declarables(events,jobs,dead,notifications,ai,notificationsDead,aiDead,
            BindingBuilder.bind(notifications).to(events).with("#"),
            BindingBuilder.bind(ai).to(jobs).with("analisis.solicitado.v1"),
            BindingBuilder.bind(notificationsDead).to(dead).with("notificaciones"),
            BindingBuilder.bind(aiDead).to(dead).with("ia"));
    }
}
