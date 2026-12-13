package pe.edu.untels.practia.expedientes;
import java.util.*;
import java.time.Instant;
import java.nio.file.*;
import java.io.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import pe.edu.untels.practia.expedientes.application.dto.*;
import pe.edu.untels.practia.expedientes.application.port.ArchivoFormatoPort;
import pe.edu.untels.practia.expedientes.application.usecase.*;
import pe.edu.untels.practia.expedientes.domain.model.*;
import pe.edu.untels.practia.expedientes.domain.repository.CatalogoRequisitosRepository;
import pe.edu.untels.practia.expedientes.infrastructure.storage.VolumenArchivoFormatoAdapter;
import pe.edu.untels.practia.expedientes.interfaces.rest.*;
import org.springframework.security.oauth2.jwt.Jwt;

class ConsultarRequisitosTest {
    @TempDir Path directory;
    private final UUID escuela=UUID.randomUUID(),usuario=UUID.randomUUID(),requisitoId=UUID.randomUUID();
    private ContextoEstudiante contexto(){return new ContextoEstudiante(usuario,escuela);}
    private CatalogoRequisitos catalogo(CatalogoRequisitos.Estado estado,List<RequisitoDocumental> items){return new CatalogoRequisitos(UUID.randomUUID(),escuela,"Escuela de prueba","v1",estado,"Fixture técnica; no es un requisito institucional",Instant.parse("2026-12-13T00:00:00Z"),items);}
    private RequisitoDocumental requisito(int orden){return new RequisitoDocumental(requisitoId,"RQ-01","Referencia de prueba","Descripción",orden,"prueba.pdf","formato-prueba.pdf");}
    private ArchivoFormatoPort puerto() throws IOException{return new VolumenArchivoFormatoAdapter(directory.toString());}

    @Test void consultaUsaLaEscuelaDelContextoYOrdenaSinExponerRutas() throws Exception {
        var c=catalogo(CatalogoRequisitos.Estado.VALIDADO,List.of(requisito(2),new RequisitoDocumental(UUID.randomUUID(),"RQ-02","Otro","Descripción",1,null,null)));
        CatalogoRequisitosRepository repository=id->{assertEquals(escuela,id);return Optional.of(c);};
        var result=new ConsultarRequisitosUseCase(repository,puerto()).ejecutar(contexto());
        assertEquals(escuela,result.escuelaId());assertEquals("RQ-02",result.requisitos().getFirst().codigo());
        assertFalse(result.requisitos().getLast().formatoDisponible());assertNull(result.requisitos().getLast().formatoNombre());
        assertFalse(result.toString().contains("prueba.pdf"));
    }
    @Test void escuelaSinCatalogoNoRecibeElCatalogoDeOtraEscuela() throws Exception {
        CatalogoRequisitosRepository repository=id->id.equals(escuela)?Optional.of(catalogo(CatalogoRequisitos.Estado.VALIDADO,List.of())):Optional.empty();
        var error=assertThrows(ConsultaCatalogoException.class,()->new ConsultarRequisitosUseCase(repository,puerto()).ejecutar(new ContextoEstudiante(usuario,UUID.randomUUID())));
        assertEquals(ConsultaCatalogoException.Tipo.CATALOGO_NO_DISPONIBLE,error.tipo());
    }
    @Test void catalogoVacioSeDevuelveSinInventarRequisitos() throws Exception {
        var result=new ConsultarRequisitosUseCase(id->Optional.of(catalogo(CatalogoRequisitos.Estado.VALIDADO,List.of())),puerto()).ejecutar(contexto());
        assertTrue(result.requisitos().isEmpty());
    }
    @Test void borradorNuncaPublicaUnArchivoAunqueExista() throws Exception {
        var archivos=puerto();Files.writeString(directory.resolve("formatos/prueba.pdf"),"fixture");
        var repo=(CatalogoRequisitosRepository)id->Optional.of(catalogo(CatalogoRequisitos.Estado.BORRADOR,List.of(requisito(1))));
        assertFalse(new ConsultarRequisitosUseCase(repo,archivos).ejecutar(contexto()).requisitos().getFirst().formatoDisponible());
        assertThrows(ConsultaCatalogoException.class,()->new DescargarFormatoUseCase(repo,archivos).ejecutar(contexto(),requisitoId));
    }
    @Test void descargaFormatoValidadoConBytesYNombreEsperados() throws Exception {
        var archivos=puerto();byte[] data="Fixture técnica de descarga; no es formato oficial".getBytes(java.nio.charset.StandardCharsets.UTF_8);Files.write(directory.resolve("formatos/prueba.pdf"),data);
        var repo=(CatalogoRequisitosRepository)id->Optional.of(catalogo(CatalogoRequisitos.Estado.VALIDADO,List.of(requisito(1))));
        var result=new ConsultarRequisitosUseCase(repo,archivos).ejecutar(contexto());assertTrue(result.requisitos().getFirst().formatoDisponible());
        var file=new DescargarFormatoUseCase(repo,archivos).ejecutar(contexto(),requisitoId);
        try(var stream=file.contenido()){assertArrayEquals(data,stream.readAllBytes());}
        assertEquals("formato-prueba.pdf",file.nombre());assertEquals(data.length,file.tamanio());
    }
    @Test void requisitoAjenoNoPermiteDescargaAunqueElArchivoExista() throws Exception {
        var archivos=puerto();Files.writeString(directory.resolve("formatos/prueba.pdf"),"fixture");
        var usecase=new DescargarFormatoUseCase(id->Optional.of(catalogo(CatalogoRequisitos.Estado.VALIDADO,List.of(requisito(1)))),archivos);
        var error=assertThrows(ConsultaCatalogoException.class,()->usecase.ejecutar(contexto(),UUID.randomUUID()));
        assertEquals(ConsultaCatalogoException.Tipo.FORMATO_NO_DISPONIBLE,error.tipo());
    }
    @Test void archivoFaltanteNoSePublicaNiSeDescarga() throws Exception {
        var archivos=puerto();var repo=(CatalogoRequisitosRepository)id->Optional.of(catalogo(CatalogoRequisitos.Estado.VALIDADO,List.of(requisito(1))));
        assertFalse(new ConsultarRequisitosUseCase(repo,archivos).ejecutar(contexto()).requisitos().getFirst().formatoDisponible());
        assertThrows(ConsultaCatalogoException.class,()->new DescargarFormatoUseCase(repo,archivos).ejecutar(contexto(),requisitoId));
    }
    @Test void rutasExternasAbsolutasYDirectoriosNoSeExponen() throws Exception {
        var archivos=puerto();Files.writeString(directory.resolve("secreto.txt"),"contenido privado");
        assertFalse(archivos.disponible("../secreto.txt"));assertFalse(archivos.disponible(directory.resolve("secreto.txt").toString()));
        assertFalse(archivos.disponible(null));assertFalse(archivos.disponible(""));assertFalse(archivos.disponible("."));
        assertThrows(ConsultaCatalogoException.class,()->archivos.abrir("../secreto.txt","secreto.txt"));
    }
    @Test void nombresDeDescargaNoContienenSeparadoresNiSaltosDeLinea(){
        String name=ConsultarRequisitosUseCase.nombreSeguro("../formato\r\n.pdf");
        assertFalse(name.contains("/"));assertFalse(name.contains("\r"));assertFalse(name.contains("\n"));
    }
    @Test void controladorRechazaRolNoEstudianteYEscuelaAusente() throws Exception {
        var archivos=puerto();var repo=(CatalogoRequisitosRepository)id->Optional.of(catalogo(CatalogoRequisitos.Estado.VALIDADO,List.of()));
        var controller=new RequisitosController(new ConsultarRequisitosUseCase(repo,archivos),new DescargarFormatoUseCase(repo,archivos));
        var docente=Jwt.withTokenValue("fixture").header("alg","none").subject(usuario.toString()).claim("roles",List.of("DOCENTE")).claim("escuela_id",escuela.toString()).build();
        assertEquals(ConsultaCatalogoException.Tipo.SIN_ACCESO,assertThrows(ConsultaCatalogoException.class,()->controller.consultar(docente)).tipo());
        var sinEscuela=Jwt.withTokenValue("fixture").header("alg","none").subject(usuario.toString()).claim("roles",List.of("ESTUDIANTE")).build();
        assertEquals(ConsultaCatalogoException.Tipo.SIN_ACCESO,assertThrows(ConsultaCatalogoException.class,()->controller.consultar(sinEscuela)).tipo());
    }
}
