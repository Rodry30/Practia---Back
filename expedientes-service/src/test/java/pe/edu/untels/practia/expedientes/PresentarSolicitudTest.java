package pe.edu.untels.practia.expedientes;
import java.util.*;
import java.time.Instant;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.transaction.*;
import org.springframework.transaction.support.*;
import org.springframework.security.oauth2.jwt.Jwt;
import pe.edu.untels.practia.expedientes.domain.model.SolicitudConstancia;
import pe.edu.untels.practia.expedientes.domain.repository.SolicitudRepository;
import pe.edu.untels.practia.expedientes.application.dto.*;
import pe.edu.untels.practia.expedientes.application.usecase.*;
import pe.edu.untels.practia.expedientes.infrastructure.storage.VolumenArchivoSolicitudAdapter;
import pe.edu.untels.practia.expedientes.interfaces.rest.SolicitudesController;

class PresentarSolicitudTest {
 @TempDir Path dir;
 final UUID escuela=UUID.randomUUID(),estudiante=UUID.randomUUID(),clave=UUID.randomUUID();
 final List<String> tipos=List.of("RQ-01","RQ-02","RQ-03","RQ-04","RQ-05","RQ-06");
 static final byte[] PDF="%PDF-1.7\nArchivo técnico aislado\n%%EOF\n".getBytes(StandardCharsets.UTF_8);
 SolicitudConstancia.Politica politica(){return new SolicitudConstancia.Politica(escuela,"v1","Fixture técnica",false,tipos);}
 List<AdjuntoSolicitud> adjuntos(){return tipos.stream().map(t->AdjuntoSolicitud.pdf(t,t+".pdf",PDF)).toList();}
 PresentarSolicitudUseCase.Comando comando(){return new PresentarSolicitudUseCase.Comando(clave,"Constancia",true,"v1",adjuntos());}
 ContextoEstudiante contexto(){return new ContextoEstudiante(estudiante,escuela);}
 static class TestTx extends AbstractPlatformTransactionManager {
  protected Object doGetTransaction(){return new Object();}
  protected void doBegin(Object t,TransactionDefinition d){}
  protected void doCommit(DefaultTransactionStatus s){}
  protected void doRollback(DefaultTransactionStatus s){}
 }
 SolicitudRepository repo(){var r=mock(SolicitudRepository.class);when(r.politica(escuela)).thenReturn(Optional.of(politica()));when(r.siguienteNumero(escuela)).thenReturn("PRA-2026-000001");return r;}
 @Test void seisAdjuntosUnaVezCadaUno(){assertDoesNotThrow(()->SolicitudConstancia.validarAdjuntos(tipos,politica()));assertThrows(IllegalArgumentException.class,()->SolicitudConstancia.validarAdjuntos(tipos.subList(0,5),politica()));}
 @Test void duplicadosONoConfiguradosNoCompletanExpediente(){var x=new ArrayList<>(tipos);x.set(5,"RQ-01");assertThrows(IllegalArgumentException.class,()->SolicitudConstancia.validarAdjuntos(x,politica()));x.set(5,"AJENO");assertThrows(IllegalArgumentException.class,()->SolicitudConstancia.validarAdjuntos(x,politica()));}
 @Test void rechazaVacioExtensionFalsaYCabeceraInvalida(){assertEquals(400,assertThrows(SolicitudException.class,()->AdjuntoSolicitud.pdf("RQ-01","a.pdf",new byte[0])).status());assertEquals(415,assertThrows(SolicitudException.class,()->AdjuntoSolicitud.pdf("RQ-01","a.exe",PDF)).status());assertEquals(415,assertThrows(SolicitudException.class,()->AdjuntoSolicitud.pdf("RQ-01","a.pdf","hola mundo falso".getBytes())).status());}
 @Test void limitaArchivoADiezMB(){assertEquals(413,assertThrows(SolicitudException.class,()->AdjuntoSolicitud.pdf("RQ-01","a.pdf",new byte[10*1024*1024+1])).status());}
 @Test void saneaNombreSinCambiarBytes(){var a=AdjuntoSolicitud.pdf("RQ-01","../carpeta\\a\r\n.pdf",PDF);assertFalse(a.nombre().matches(".*[/\\\\\\r\\n].*"));byte[] bytes=a.contenido();bytes[0]=0;assertEquals('%',a.contenido()[0]);}
 @Test void huellaIgnoraOrdenPeroDistingueContenido(){var c=comando();var reversed=new ArrayList<>(c.adjuntos());Collections.reverse(reversed);assertEquals(PresentarSolicitudUseCase.huella(c),PresentarSolicitudUseCase.huella(new PresentarSolicitudUseCase.Comando(clave,"Constancia",true,"v1",reversed)));assertNotEquals(PresentarSolicitudUseCase.huella(c),PresentarSolicitudUseCase.huella(new PresentarSolicitudUseCase.Comando(clave,"Otro",true,"v1",reversed)));}
 @Test void persisteReciboConTitularYEstadoCorrectos()throws Exception {var r=repo();var storage=new VolumenArchivoSolicitudAdapter(dir.toString());var service=new PresentarSolicitudUseCase(r,storage,new TestTx());var result=service.ejecutar(contexto(),comando());assertTrue(result.nuevo());assertEquals("PRESENTADO",result.solicitud().estado());assertEquals(6,result.solicitud().documentos().size());verify(r).siguienteNumero(escuela);verify(r).guardar(argThat(s->s.estudianteId().equals(estudiante)&&s.escuelaId().equals(escuela)&&s.documentos().size()==6));assertFalse(result.solicitud().toString().contains("archivoRef"));try(var files=Files.walk(dir)){assertEquals(6,files.filter(Files::isRegularFile).count());}}
 @Test void reintentoIdenticoDevuelveReciboSinNuevosArchivos(){var r=repo();var c=comando();var old=new SolicitudConstancia(UUID.randomUUID(),"PRA-2026-000002",estudiante,escuela,"PRESENTADO",Instant.now(),"Constancia","v1",clave,PresentarSolicitudUseCase.huella(c),List.of());when(r.porClave(estudiante,escuela,clave)).thenReturn(Optional.of(old));var service=new PresentarSolicitudUseCase(r,new VolumenArchivoSolicitudAdapter(dir.toString()),new TestTx());var result=service.ejecutar(contexto(),c);assertFalse(result.nuevo());assertEquals(old.id(),result.solicitud().id());verify(r,never()).siguienteNumero(any());verify(r,never()).guardar(any());verify(r,never()).politica(any());assertFalse(Files.exists(dir.resolve("solicitudes")));}
 @Test void mismaClaveConOtrosDatosDaConflicto(){var r=repo();var old=new SolicitudConstancia(UUID.randomUUID(),"X",estudiante,escuela,"PRESENTADO",Instant.now(),"X","v1",clave,"otra-huella",List.of());when(r.porClave(estudiante,escuela,clave)).thenReturn(Optional.of(old));var service=new PresentarSolicitudUseCase(r,new VolumenArchivoSolicitudAdapter(dir.toString()),new TestTx());assertEquals(409,assertThrows(SolicitudException.class,()->service.ejecutar(contexto(),comando())).status());verify(r,never()).guardar(any());}
 @Test void falloDePersistenciaRevierteLosArchivos()throws Exception {var r=repo();doThrow(new IllegalStateException("Fixture de fallo SQL")).when(r).guardar(any());var service=new PresentarSolicitudUseCase(r,new VolumenArchivoSolicitudAdapter(dir.toString()),new TestTx());assertThrows(IllegalStateException.class,()->service.ejecutar(contexto(),comando()));try(var files=Files.walk(dir)){assertEquals(0,files.filter(Files::isRegularFile).count());}}
 @Test void politicaModificadaNoCreaArchivos(){var r=repo();var service=new PresentarSolicitudUseCase(r,new VolumenArchivoSolicitudAdapter(dir.toString()),new TestTx());var c=new PresentarSolicitudUseCase.Comando(clave,"Constancia",true,"antigua",adjuntos());assertEquals("POLITICA_CAMBIO",assertThrows(SolicitudException.class,()->service.ejecutar(contexto(),c)).codigo());assertFalse(Files.exists(dir.resolve("solicitudes")));}
 @Test void declaracionYAsuntoObligatorios(){var service=new PresentarSolicitudUseCase(repo(),new VolumenArchivoSolicitudAdapter(dir.toString()),new TestTx());for(var c:List.of(new PresentarSolicitudUseCase.Comando(clave," ",true,"v1",adjuntos()),new PresentarSolicitudUseCase.Comando(clave,"Constancia",false,"v1",adjuntos())))assertEquals(400,assertThrows(SolicitudException.class,()->service.ejecutar(contexto(),c)).status());}
 @Test void volumenNoAbreArchivosExternosNiDirectorios()throws Exception {var storage=new VolumenArchivoSolicitudAdapter(dir.toString());UUID id=UUID.randomUUID();String ref=storage.guardar(id,UUID.randomUUID(),PDF);try(var in=storage.abrir(ref)){assertArrayEquals(PDF,in.readAllBytes());}for(String p:List.of("../secreto.pdf",dir.toString(),id.toString()))assertThrows(SolicitudException.class,()->storage.abrir(p));}
 @Test void jwtDebeSerEstudianteYContenerEscuela(){for(String rol:List.of("DOCENTE","SECRETARIA","COMISION")){var jwt=Jwt.withTokenValue("test").header("alg","none").subject(estudiante.toString()).claim("roles",List.of(rol)).claim("escuela_id",escuela.toString()).build();assertEquals(403,assertThrows(SolicitudException.class,()->SolicitudesController.contexto(jwt)).status());}var jwt=Jwt.withTokenValue("test").header("alg","none").subject(estudiante.toString()).claim("roles",List.of("ESTUDIANTE")).build();assertThrows(SolicitudException.class,()->SolicitudesController.contexto(jwt));}
}
