package pe.edu.untels.practia.expedientes.application.dto;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
public record CatalogoRequisitosDto(UUID escuelaId,String escuelaNombre,String version,String estadoValidacion,String fuente,Instant actualizadoEn,List<RequisitoDto> requisitos) {
    public record RequisitoDto(UUID id,String codigo,String nombre,String descripcion,int orden,boolean formatoDisponible,String formatoNombre) {}
}
