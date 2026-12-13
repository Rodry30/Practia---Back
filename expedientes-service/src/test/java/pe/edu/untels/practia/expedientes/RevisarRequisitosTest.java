package pe.edu.untels.practia.expedientes;
import java.util.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.security.oauth2.jwt.Jwt;
import pe.edu.untels.practia.expedientes.domain.model.*;
import pe.edu.untels.practia.expedientes.domain.repository.*;
import pe.edu.untels.practia.expedientes.application.dto.*;
import pe.edu.untels.practia.expedientes.application.usecase.*;
import pe.edu.untels.practia.expedientes.interfaces.rest.SecretariaExpedientesController;
class RevisarRequisitosTest {
 final UUID escuela=UUID.randomUUID(),actor=UUID.randomUUID(),id=UUID.randomUUID(),revisionId=UUID.randomUUID();
 final List<UUID> documentos=java.util.stream.IntStream.range(0,6).mapToObj(i->UUID.randomUUID()).toList();
 ContextoSecretaria contexto(){return new ContextoSecretaria(actor,escuela);}
 List<RevisionAdministrativa.Item> items(){return documentos.stream().map(d->new RevisionAdministrativa.Item(d,true,"")).toList();}
 RevisionAdministrativa crear(List<RevisionAdministrativa.Item> items){return RevisionAdministrativa.crear(revisionId,id,actor,0,documentos,items);}
 SolicitudConstancia solicitud(String estado){return new SolicitudConstancia(id,"PRA-PRUEBA",UUID.randomUUID(),escuela,estado,Instant.now(),"Fixture técnica","v1",UUID.randomUUID(),"huella",documentos.stream().map(d->new SolicitudConstancia.Documento(d,"RQ","prueba.pdf",1,"hash","privado.pdf")).toList());}
 SolicitudRepository solicitudes=mock(SolicitudRepository.class);RevisionAdministrativaRepository revisiones=mock(RevisionAdministrativaRepository.class);
 RevisarRequisitosUseCase servicio(){when(revisiones.version(id,escuela,true)).thenReturn(Optional.of(0));when(solicitudes.porEscuela(id,escuela)).thenReturn(Optional.of(solicitud("PRESENTADO")));return new RevisarRequisitosUseCase(solicitudes,revisiones,mock(DerivacionComisionRepository.class));}
 @Test void todosConformesHabilitanRequisitosConformes(){var r=crear(items());assertEquals("CONFORME",r.resultado());assertEquals("REQUISITOS_CONFORMES",r.estadoDestino());}
 @Test void documentoNoConformeRechazaConMotivoNormalizado(){var i=new ArrayList<>(items());i.set(0,new RevisionAdministrativa.Item(documentos.getFirst(),false,"  Pago ilegible  "));var r=crear(i);assertEquals("RECHAZADO",r.estadoDestino());assertEquals("Pago ilegible",r.items().stream().filter(x->!x.conforme()).findFirst().orElseThrow().observacion());}
 @Test void noConformeExigeMotivo(){var i=new ArrayList<>(items());i.set(0,new RevisionAdministrativa.Item(documentos.getFirst(),false," "));assertThrows(IllegalArgumentException.class,()->crear(i));}
 @Test void todosLosDocumentosDebenTenerDecision(){assertThrows(IllegalArgumentException.class,()->crear(items().subList(0,5)));var i=new ArrayList<>(items());i.set(0,new RevisionAdministrativa.Item(documentos.getFirst(),null,""));assertThrows(IllegalArgumentException.class,()->crear(i));}
 @Test void noAdmiteDocumentosDuplicadosONoPertenecientes(){for(UUID d:List.of(documentos.get(1),UUID.randomUUID())){var i=new ArrayList<>(items());i.set(0,new RevisionAdministrativa.Item(d,true,""));assertThrows(IllegalArgumentException.class,()->crear(i));}}
 @Test void limitaMotivosAMilQuinientosCaracteres(){var i=new ArrayList<>(items());i.set(0,new RevisionAdministrativa.Item(documentos.getFirst(),false,"a".repeat(1501)));assertThrows(IllegalArgumentException.class,()->crear(i));}
 @Test void huellaIgnoraOrdenYDetectaCambiosDeActorOVersion(){var i=new ArrayList<>(items());Collections.reverse(i);assertEquals(crear(items()).huella(),crear(i).huella());assertNotEquals(crear(items()).huella(),RevisionAdministrativa.crear(revisionId,id,UUID.randomUUID(),0,documentos,i).huella());assertNotEquals(crear(items()).huella(),RevisionAdministrativa.crear(revisionId,id,actor,1,documentos,i).huella());}
 @Test void guardaResultadoConActorEscuelaYVersion(){var s=servicio();var result=s.ejecutar(contexto(),id,new RevisarRequisitosUseCase.Comando(revisionId,0,items()));assertTrue(result.nuevo());assertEquals(1,result.version());verify(revisiones).guardar(argThat(r->r.secretariaId().equals(actor)&&r.expedienteId().equals(id)&&r.items().size()==6),eq(escuela),eq(0));}
 @Test void reintentoMismoIdYContenidoNoVuelveAGuardar(){var s=servicio();when(revisiones.buscar(id)).thenReturn(Optional.of(crear(items())));var result=s.ejecutar(contexto(),id,new RevisarRequisitosUseCase.Comando(revisionId,0,items()));assertFalse(result.nuevo());verify(revisiones,never()).guardar(any(),any(),anyInt());}
 @Test void noSobrescribeUnaRevisionAnterior(){var s=servicio();when(revisiones.buscar(id)).thenReturn(Optional.of(crear(items())));assertEquals(409,assertThrows(SolicitudException.class,()->s.ejecutar(contexto(),id,new RevisarRequisitosUseCase.Comando(UUID.randomUUID(),0,items()))).status());verify(revisiones,never()).guardar(any(),any(),anyInt());}
 @Test void versionObsoletaNoGuarda(){var s=servicio();assertEquals(409,assertThrows(SolicitudException.class,()->s.ejecutar(contexto(),id,new RevisarRequisitosUseCase.Comando(revisionId,1,items()))).status());verify(revisiones,never()).guardar(any(),any(),anyInt());}
 @Test void escuelaAjenaNoConsultaRevisionNiDocumentos(){var s=servicio();var otro=new ContextoSecretaria(actor,UUID.randomUUID());assertEquals(404,assertThrows(SolicitudException.class,()->s.ejecutar(otro,id,new RevisarRequisitosUseCase.Comando(revisionId,0,items()))).status());verify(revisiones,never()).buscar(any());}
 @Test void bandejaPaginaYEscuelaSonControladas(){var s=new RevisarRequisitosUseCase(solicitudes,revisiones,mock(DerivacionComisionRepository.class));when(revisiones.listar(escuela,"PRESENTADO",3,2)).thenReturn(List.of(new RevisionAdministrativaRepository.Resumen(id,"A","B",actor,"PRESENTADO",Instant.now(),0),new RevisionAdministrativaRepository.Resumen(id,"A","B",actor,"PRESENTADO",Instant.now(),0),new RevisionAdministrativaRepository.Resumen(id,"A","B",actor,"PRESENTADO",Instant.now(),0)));var b=s.listar(contexto(),"PRESENTADO",1,2);assertTrue(b.hayMas());assertEquals(2,b.expedientes().size());assertThrows(SolicitudException.class,()->s.listar(contexto(),"OTRO",0,20));assertThrows(SolicitudException.class,()->s.listar(contexto(),"",-1,20));assertThrows(SolicitudException.class,()->s.listar(contexto(),"",0,51));}
 @Test void contextoSoloAdmiteSecretariaConEscuela(){for(String rol:List.of("ESTUDIANTE","DOCENTE","COMISION")){var j=Jwt.withTokenValue("prueba").header("alg","none").subject(actor.toString()).claim("roles",List.of(rol)).claim("escuela_id",escuela.toString()).build();assertEquals(403,assertThrows(SolicitudException.class,()->SecretariaExpedientesController.contexto(j)).status());}var j=Jwt.withTokenValue("prueba").header("alg","none").subject(actor.toString()).claim("roles",List.of("SECRETARIA")).build();assertThrows(SolicitudException.class,()->SecretariaExpedientesController.contexto(j));}
}
