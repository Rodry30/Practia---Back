package pe.edu.untels.practia.expedientes.application.port;
import java.util.*;
import java.time.Instant;
public interface SeguimientoSolicitudPort {
    record Resumen(UUID id,String numero,String asunto,String estado,Instant presentadoEn) {}
    record Hito(UUID id,String estado,Instant fecha) {}
    List<Resumen> listar(UUID estudiante,UUID escuela,int limite,int offset);
    List<Hito> historial(UUID expediente,UUID estudiante,UUID escuela,int limite);
}
