package pe.edu.untels.practia.expedientes.domain.model;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
public record CatalogoRequisitos(UUID id,UUID escuelaId,String escuelaNombre,String version,Estado estado,String fuente,Instant actualizadoEn,List<RequisitoDocumental> requisitos) {
    public enum Estado { BORRADOR, VALIDADO }
    public CatalogoRequisitos { requisitos=List.copyOf(requisitos); }
}
