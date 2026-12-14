package pe.edu.untels.practia.evaluacion.domain.repository;
import java.util.*;
import pe.edu.untels.practia.evaluacion.domain.model.RevisionInforme;
public interface RevisionInformeRepository {
 Optional<RevisionInforme> buscar(UUID version);
 void guardarConformidad(RevisionInforme revision,UUID informe,UUID escuela);
 void guardar(RevisionInforme revision,UUID informe,UUID escuela);
 void vincularIa(UUID version,UUID revision,UUID docente,UUID incorporacion,String resumen);
}
