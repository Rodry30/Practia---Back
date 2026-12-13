package pe.edu.untels.practia.expedientes.application.usecase;
import java.util.UUID;
import org.springframework.stereotype.Service;
import pe.edu.untels.practia.expedientes.application.dto.ContextoEstudiante;
import pe.edu.untels.practia.expedientes.application.port.ArchivoFormatoPort;
import pe.edu.untels.practia.expedientes.domain.repository.CatalogoRequisitosRepository;
import static pe.edu.untels.practia.expedientes.application.usecase.ConsultaCatalogoException.Tipo.*;
@Service
public class DescargarFormatoUseCase {
    private final CatalogoRequisitosRepository catalogos;private final ArchivoFormatoPort archivos;
    public DescargarFormatoUseCase(CatalogoRequisitosRepository catalogos,ArchivoFormatoPort archivos) {this.catalogos=catalogos;this.archivos=archivos;}
    public ArchivoFormatoPort.ArchivoFormato ejecutar(ContextoEstudiante contexto,UUID requisitoId) {
        var catalogo=catalogos.buscarPorEscuela(contexto.escuelaId()).orElseThrow(()->new ConsultaCatalogoException(CATALOGO_NO_DISPONIBLE,"Catálogo no disponible."));
        if(catalogo.estado()!=pe.edu.untels.practia.expedientes.domain.model.CatalogoRequisitos.Estado.VALIDADO)throw noDisponible();
        var requisito=catalogo.requisitos().stream().filter(r->r.id().equals(requisitoId)).findFirst().orElseThrow(()->noDisponible());
        if(!archivos.disponible(requisito.formatoReferencia()))throw noDisponible();
        return archivos.abrir(requisito.formatoReferencia(),ConsultarRequisitosUseCase.nombreSeguro(requisito.formatoNombre()));
    }
    private ConsultaCatalogoException noDisponible() {return new ConsultaCatalogoException(FORMATO_NO_DISPONIBLE,"El formato no está disponible.");}
}
