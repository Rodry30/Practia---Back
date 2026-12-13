package pe.edu.untels.practia.expedientes.domain.repository;
import java.util.*;
import java.time.Instant;
import pe.edu.untels.practia.expedientes.domain.model.DerivacionComision;
public interface DerivacionComisionRepository {
 record Resumen(UUID id,String numero,String asunto,UUID estudianteId,String estado,Instant derivadoEn,int version) {}
 Optional<DerivacionComision> buscar(UUID expedienteId);
 List<Resumen> listar(UUID escuelaId,int limite,int desplazamiento);
 void guardar(DerivacionComision derivacion,int versionEsperada);
}
