package pe.edu.untels.practia.expedientes.application.usecase;
import org.springframework.stereotype.Service;
import pe.edu.untels.practia.expedientes.application.dto.*;
import pe.edu.untels.practia.expedientes.application.port.ArchivoFormatoPort;
import pe.edu.untels.practia.expedientes.domain.repository.CatalogoRequisitosRepository;
import static pe.edu.untels.practia.expedientes.application.usecase.ConsultaCatalogoException.Tipo.*;
@Service
public class ConsultarRequisitosUseCase {
    private final CatalogoRequisitosRepository catalogos;
    private final ArchivoFormatoPort archivos;
    public ConsultarRequisitosUseCase(CatalogoRequisitosRepository catalogos,ArchivoFormatoPort archivos) { this.catalogos=catalogos;this.archivos=archivos; }
    public CatalogoRequisitosDto ejecutar(ContextoEstudiante contexto) {
        var c=catalogos.buscarPorEscuela(contexto.escuelaId()).orElseThrow(()->new ConsultaCatalogoException(CATALOGO_NO_DISPONIBLE,"Tu Escuela todavía no tiene un catálogo disponible."));
        var requisitos=c.requisitos().stream().sorted(java.util.Comparator.comparingInt(r->r.orden())).map(r->{
            boolean disponible=c.estado()==pe.edu.untels.practia.expedientes.domain.model.CatalogoRequisitos.Estado.VALIDADO && archivos.disponible(r.formatoReferencia());
            return new CatalogoRequisitosDto.RequisitoDto(r.id(),r.codigo(),r.nombre(),r.descripcion(),r.orden(),disponible,disponible?nombreSeguro(r.formatoNombre()):null);
        }).toList();
        return new CatalogoRequisitosDto(c.escuelaId(),c.escuelaNombre(),c.version(),c.estado().name(),c.fuente(),c.actualizadoEn(),requisitos);
    }
    public static String nombreSeguro(String nombre) {
        if(nombre==null||nombre.isBlank())return "formato";
        return nombre.replaceAll("[\\/\r\n]","_").replace((char)34, '_');
    }
}
