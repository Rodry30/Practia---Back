package pe.edu.untels.practia.expedientes;

import java.util.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import pe.edu.untels.practia.expedientes.application.usecase.*;
import pe.edu.untels.practia.expedientes.application.port.ArchivoConstanciaPort;
import pe.edu.untels.practia.expedientes.application.dto.*;
import pe.edu.untels.practia.expedientes.domain.model.*;
import pe.edu.untels.practia.expedientes.domain.repository.*;

class ConsultarConstanciaEstudianteTest {
    final UUID exp=UUID.randomUUID(),estudiante=UUID.randomUUID(),escuela=UUID.randomUUID();
    final byte[] pdf="%PDF-1.4 fixture CU05 %%EOF".getBytes();
    final SolicitudRepository solicitudes=mock(SolicitudRepository.class);
    final ConstanciaRepository repo=mock(ConstanciaRepository.class);
    final ArchivoConstanciaPort archivos=mock(ArchivoConstanciaPort.class);
    final ConsultarConstanciaEstudianteUseCase caso=new ConsultarConstanciaEstudianteUseCase(solicitudes,repo,archivos);
    ContextoEstudiante ctx(){return new ContextoEstudiante(estudiante,escuela);}
    void preparar(String estado){
        when(solicitudes.propia(exp,estudiante,escuela)).thenReturn(Optional.of(new SolicitudConstancia(exp,"PRA-TEST",estudiante,escuela,estado,Instant.now(),"Solicitud","v1",UUID.randomUUID(),"huella",List.of())));
        var c=new ConstanciaEmitida(UUID.randomUUID(),exp,"CONST-TEST",escuela,estudiante,UUID.randomUUID(),UUID.randomUUID(),UUID.randomUUID(),UUID.randomUUID(),2,UUID.randomUUID(),UUID.randomUUID(),UUID.randomUUID(),Instant.now(),"a".repeat(64),2,"constancia.pdf","privado.pdf",pdf.length,AdjuntoSolicitud.hash(pdf),true,Instant.now(),"huella");
        when(repo.buscar(exp,escuela)).thenReturn(Optional.of(c));
        when(archivos.leer("privado.pdf")).thenReturn(pdf);
    }
    @Test void titularConsultaYDescargaElMismoPdfSinMutaciones(){
        preparar("CONSTANCIA_EMITIDA");
        assertEquals("CONST-TEST",caso.consultar(ctx(),exp).numero());
        assertArrayEquals(pdf,caso.descargar(ctx(),exp).contenido());
        verify(repo,never()).guardar(any());verify(archivos,never()).guardar(any(),any(),any());
    }
    @Test void otroEstudianteUOtraEscuelaNoAccedenAlArchivo(){
        preparar("CONSTANCIA_EMITIDA");
        for(var c:List.of(new ContextoEstudiante(UUID.randomUUID(),escuela),new ContextoEstudiante(estudiante,UUID.randomUUID())))
            assertEquals(404,assertThrows(SolicitudException.class,()->caso.descargar(c,exp)).status());
        verifyNoInteractions(archivos);verify(repo,never()).buscar(any(),any());
    }
    @Test void expedienteNoEmitidoNoPermiteDescargar(){
        preparar("DERIVADO_COMISION");
        assertEquals(404,assertThrows(SolicitudException.class,()->caso.descargar(ctx(),exp)).status());
        verifyNoInteractions(archivos);verify(repo,never()).buscar(any(),any());
    }
    @Test void hashDiferenteBloqueaPdfAlteradoAunqueElTamanoCoincida(){
        preparar("CONSTANCIA_EMITIDA");byte[] alterado=pdf.clone();alterado[10]^=1;
        when(archivos.leer("privado.pdf")).thenReturn(alterado);
        assertEquals(503,assertThrows(SolicitudException.class,()->caso.descargar(ctx(),exp)).status());
    }
    @Test void paginaSeFiltraPorTitularYEscuelaYRechazaLimitesInvalidos(){
        when(repo.listarPropias(estudiante,escuela,21,20)).thenReturn(List.of());
        assertTrue(caso.listar(ctx(),1,20).constancias().isEmpty());
        verify(repo).listarPropias(estudiante,escuela,21,20);
        assertEquals(400,assertThrows(SolicitudException.class,()->caso.listar(ctx(),-1,20)).status());
        assertEquals(400,assertThrows(SolicitudException.class,()->caso.listar(ctx(),0,51)).status());
    }
}
