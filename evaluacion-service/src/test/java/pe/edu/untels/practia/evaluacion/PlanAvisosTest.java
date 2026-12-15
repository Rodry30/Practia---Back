package pe.edu.untels.practia.evaluacion;
import java.util.*;import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;
import pe.edu.untels.practia.evaluacion.infrastructure.messaging.PlanAvisos;
class PlanAvisosTest {
 final UUID escuela=UUID.randomUUID(),estudiante=UUID.randomUUID(),docente=UUID.randomUUID(),informe=UUID.randomUUID(),exp=UUID.randomUUID();
 PlanAvisos.Datos datos(UUID remitente){return new PlanAvisos.Datos(escuela,estudiante,docente,informe,exp,docente,remitente);}
 @Test void mensajeLlegaSoloAlOtroParticipante(){var alDocente=PlanAvisos.crear("MensajeInformeEnviado",datos(estudiante)).getFirst();assertEquals(docente,alDocente.destinatario());assertEquals("/chat/"+exp,alDocente.destino());assertEquals(estudiante,PlanAvisos.crear("MensajeInformeEnviado",datos(docente)).getFirst().destinatario());}
 @Test void observacionesSeComunicanEnSuEtapa(){assertEquals("COMISION",PlanAvisos.crear("InformeObservadoPorDocente",datos(null)).getFirst().rol());assertEquals("SECRETARIA",PlanAvisos.crear("ObservacionesFormalizadas",datos(null)).getFirst().rol());assertEquals(estudiante,PlanAvisos.crear("ObservacionesComunicadasAlEstudiante",datos(null)).getFirst().destinatario());assertEquals(docente,PlanAvisos.crear("AnalisisPreliminarCompletado",datos(null)).getFirst().destinatario());}
}
