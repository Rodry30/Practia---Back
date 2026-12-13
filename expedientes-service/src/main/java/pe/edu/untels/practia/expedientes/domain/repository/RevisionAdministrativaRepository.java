package pe.edu.untels.practia.expedientes.domain.repository;
import java.util.*;
import java.time.Instant;
import pe.edu.untels.practia.expedientes.domain.model.RevisionAdministrativa;
public interface RevisionAdministrativaRepository {
 record Resumen(UUID id,String numero,String asunto,UUID estudianteId,String estado,Instant presentadoEn,int version) {}
 List<Resumen> listar(UUID escuelaId,String estado,int limite,int desplazamiento);
 Optional<Integer> version(UUID id,UUID escuelaId,boolean bloquear);
 Optional<RevisionAdministrativa> buscar(UUID expedienteId);
 void guardar(RevisionAdministrativa revision,UUID escuelaId,int versionEsperada);
}
