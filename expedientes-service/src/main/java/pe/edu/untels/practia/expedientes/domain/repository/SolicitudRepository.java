package pe.edu.untels.practia.expedientes.domain.repository;
import java.util.*;
import pe.edu.untels.practia.expedientes.domain.model.SolicitudConstancia;
public interface SolicitudRepository {
 Optional<SolicitudConstancia.Politica> politica(UUID escuelaId);
 void bloquearEnvio(UUID estudianteId,UUID escuelaId,UUID clave);
 Optional<SolicitudConstancia> porClave(UUID estudianteId,UUID escuelaId,UUID clave);
 Optional<SolicitudConstancia> propia(UUID id,UUID estudianteId,UUID escuelaId);
 Optional<SolicitudConstancia> porEscuela(UUID id,UUID escuelaId);
 String siguienteNumero(UUID escuelaId);
 void guardar(SolicitudConstancia solicitud);
}
