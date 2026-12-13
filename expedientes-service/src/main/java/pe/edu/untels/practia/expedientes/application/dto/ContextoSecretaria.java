package pe.edu.untels.practia.expedientes.application.dto;
import java.util.*;
public record ContextoSecretaria(UUID usuarioId,UUID escuelaId){public ContextoSecretaria {Objects.requireNonNull(usuarioId);Objects.requireNonNull(escuelaId);}}
