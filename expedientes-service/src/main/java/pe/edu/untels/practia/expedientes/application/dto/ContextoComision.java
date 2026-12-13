package pe.edu.untels.practia.expedientes.application.dto;
import java.util.*;
public record ContextoComision(UUID usuarioId,UUID escuelaId){public ContextoComision {Objects.requireNonNull(usuarioId);Objects.requireNonNull(escuelaId);}}
