package pe.edu.untels.practia.evaluacion.application.usecase;
import java.util.*;import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import pe.edu.untels.practia.evaluacion.application.port.ChatInformePort;
@Service
public class ChatInformeUseCase {
 private final ChatInformePort repo;private final TransactionTemplate tx;
 public ChatInformeUseCase(ChatInformePort r,PlatformTransactionManager m){repo=r;tx=new TransactionTemplate(m);}
 public record Contexto(UUID actor,UUID escuela,boolean docente){}
 public record Resumen(UUID expedienteId,String docenteNombre,String nombreInforme){}
 public record Conversaciones(List<Resumen> conversaciones,int pagina,int tamanio,boolean hayMas){}
 public record MensajeDto(UUID id,long secuencia,String contenido,Instant fecha,boolean propio,String rolRemitente){}
 public record Historial(Resumen conversacion,List<MensajeDto> mensajes,boolean hayMas){}
 public record Comando(UUID mensajeId,String contenido){}
 public record Resultado(MensajeDto mensaje,boolean nuevo){}
 private ChatInformePort.Informe propio(Contexto c,UUID exp){return repo.propio(exp,c.actor(),c.escuela(),c.docente()).orElseThrow(()->new AsignacionException(404,"CHAT_NO_DISPONIBLE","El chat no está disponible para tu cuenta o el informe todavía no fue enviado al docente."));}
 private Resumen resumen(ChatInformePort.Informe i){return new Resumen(i.expedienteId(),i.docenteNombre(),i.nombreInforme());}
 private MensajeDto dto(ChatInformePort.Mensaje m,ChatInformePort.Informe i,Contexto c){return new MensajeDto(m.id(),m.secuencia(),m.contenido(),m.fecha(),m.remitenteId().equals(c.actor()),m.remitenteId().equals(i.estudianteId())?"ESTUDIANTE":"DOCENTE");}
 public Conversaciones listar(Contexto c,int pagina,int tamanio){if(pagina<0||pagina>10000||tamanio<1||tamanio>50)throw new AsignacionException(400,"PAGINA_INVALIDA","Revisa la página solicitada.");var l=repo.listar(c.actor(),c.escuela(),c.docente(),tamanio+1,pagina*tamanio);return new Conversaciones(l.stream().limit(tamanio).map(this::resumen).toList(),pagina,tamanio,l.size()>tamanio);}
 public Historial consultar(Contexto c,UUID exp,Long despues,Long antes){var i=propio(c,exp);if((despues!=null&&despues<0)||(antes!=null&&antes<1)||(despues!=null&&antes!=null))throw new AsignacionException(400,"CURSOR_INVALIDO","Revisa la posición del historial.");var l=repo.mensajes(i.id(),despues,antes,51);var visibles=new ArrayList<>(l.stream().limit(50).toList());visibles.sort(Comparator.comparingLong(ChatInformePort.Mensaje::secuencia));return new Historial(resumen(i),visibles.stream().map(m->dto(m,i,c)).toList(),l.size()>50);}
 public Resultado enviar(Contexto c,UUID exp,Comando cmd){propio(c,exp);if(cmd==null||cmd.mensajeId()==null||cmd.contenido()==null)throw new AsignacionException(400,"MENSAJE_INVALIDO","Escribe un mensaje de hasta 2000 caracteres.");String texto=cmd.contenido().strip();if(texto.isBlank()||texto.length()>2000||texto.codePoints().anyMatch(x->Character.isISOControl(x)&&x!='\n'&&x!='\r'&&x!='\t'))throw new AsignacionException(400,"MENSAJE_INVALIDO","Escribe texto sin caracteres de control, de hasta 2000 caracteres.");
  return tx.execute(status->{repo.bloquear(exp,c.escuela());var i=propio(c,exp);var old=repo.mensaje(cmd.mensajeId());if(old.isPresent()){var m=old.get();if(!m.informeId().equals(i.id())||!m.remitenteId().equals(c.actor())||!m.contenido().equals(texto))throw new AsignacionException(409,"MENSAJE_EN_CONFLICTO","El identificador ya se utilizó con otros datos. Actualiza la conversación.");return new Resultado(dto(m,i,c),false);}return new Resultado(dto(repo.guardar(cmd.mensajeId(),i,c.actor(),texto),i,c),true);});
 }
}
