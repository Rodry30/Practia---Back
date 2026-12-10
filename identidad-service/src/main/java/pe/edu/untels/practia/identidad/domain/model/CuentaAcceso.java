package pe.edu.untels.practia.identidad.domain.model;
import java.util.UUID;
public record CuentaAcceso(UUID id, String passwordHash, String nombre, String rol, UUID escuelaId, boolean activo) {}
