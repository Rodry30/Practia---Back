package pe.edu.untels.practia.expedientes.application.dto;
import java.util.Objects;
import java.util.UUID;
public record ContextoEstudiante(UUID usuarioId,UUID escuelaId) {
    public ContextoEstudiante { Objects.requireNonNull(usuarioId);Objects.requireNonNull(escuelaId); }
}
