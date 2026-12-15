package pe.edu.untels.practia.asistenciaia.infrastructure.messaging;
import java.util.*;
public final class PlanAvisos {
 public record Datos(UUID escuela,UUID estudiante,UUID docente,UUID informe,UUID expediente,UUID solicitante,UUID remitente){}
 public record Aviso(String rol,UUID destinatario,String titulo,String contenido,String destino){}
 public static List<Aviso> crear(String tipo,Datos d){
  Aviso aviso=switch(tipo){
   case "SolicitudConstanciaPresentada" -> new Aviso("SECRETARIA",null,"Solicitud recibida","Hay una solicitud de constancia pendiente de revisar.","/secretaria/expedientes/"+d.expediente());
   case "RequisitosExpedienteRevisados" -> new Aviso("ESTUDIANTE",d.estudiante(),"Requisitos revisados","Secretaría registró la revisión de los requisitos de tu solicitud.","/mis-solicitudes/"+d.expediente());
   case "ExpedienteDerivadoComision" -> new Aviso("COMISION",null,"Expediente derivado","Secretaría remitió un expediente a la Comisión.","/comision/expedientes/"+d.expediente());
   case "ConstanciaEmitida" -> new Aviso("ESTUDIANTE",d.estudiante(),"Constancia disponible","Tu constancia ya está disponible para descargar.","/constancias/"+d.expediente());
   case "DocenteCalificadorAsignado" -> new Aviso("DOCENTE",d.docente(),"Asignación registrada","La Comisión te asignó un informe. Aparecerá en tu bandeja cuando complete el envío.","/docente/informes");
   case "InformeDerivadoAlDocente", "InformeCorregidoRemitidoAlDocente" -> new Aviso("DOCENTE",d.docente(),"Informe recibido","Tienes una versión de informe pendiente de revisión.","/docente/informes/"+d.informe());
   case "InformeObservadoPorDocente" -> new Aviso("COMISION",null,"Revisión con observaciones","El docente registró observaciones para su formalización.","/comision/expedientes/"+d.expediente());
   case "ObservacionesFormalizadas" -> new Aviso("SECRETARIA",null,"Observaciones formalizadas","La Comisión formalizó observaciones pendientes de comunicar.","/secretaria/observaciones/"+d.expediente());
   case "ObservacionesComunicadasAlEstudiante" -> new Aviso("ESTUDIANTE",d.estudiante(),"Observaciones disponibles","Secretaría comunicó observaciones a tu informe. Consulta el detalle para subsanar.","/mis-observaciones/"+d.expediente());
   case "InformeSubsanadoPresentado" -> new Aviso("SECRETARIA",null,"Informe corregido recibido","El estudiante presentó una nueva versión para remitir a la Comisión.","/secretaria/subsanaciones");
   case "InformeCorregidoRemitidoAComision" -> new Aviso("COMISION",null,"Corrección recibida","Secretaría remitió una nueva versión para enviar al docente asignado.","/comision/subsanaciones");
   case "InformeConformePorDocente" -> new Aviso("COMISION",null,"Informe conforme","El docente registró conformidad. Revisa la validación de la Comisión.","/comision/validaciones");
   case "InformeValidadoPorComision" -> new Aviso("SECRETARIA",null,"Informe validado","La Comisión validó el informe para continuar con la emisión de la constancia.","/secretaria/validaciones/"+d.expediente());
   case "AnalisisPreliminarCompletado" -> new Aviso("DOCENTE",d.solicitante(),"Análisis de IA disponible","El análisis solicitado terminó. Revisa sus sugerencias antes de incorporarlas.","/docente/informes/"+d.informe());
   case "MensajeInformeEnviado" -> {
    if(Objects.equals(d.remitente(),d.estudiante())) yield new Aviso("DOCENTE",d.docente(),"Nuevo mensaje","El estudiante envió un mensaje sobre el informe.","/chat/"+d.expediente());
    if(Objects.equals(d.remitente(),d.docente())) yield new Aviso("ESTUDIANTE",d.estudiante(),"Nuevo mensaje","Tu docente envió un mensaje sobre el informe.","/chat/"+d.expediente());
    throw new IllegalArgumentException("REMITENTE_INVALIDO");
   }
   default -> null;
  };
  if(aviso==null)return List.of();
  if(d.escuela()==null||d.expediente()==null||((aviso.rol().equals("ESTUDIANTE")||aviso.rol().equals("DOCENTE"))&&aviso.destinatario()==null))throw new IllegalArgumentException("DESTINO_INCOMPLETO");
  return List.of(aviso);
 }
}
