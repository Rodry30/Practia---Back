package pe.edu.untels.practia.evaluacion.domain.repository;
import java.util.*;import java.time.Instant;import pe.edu.untels.practia.evaluacion.domain.model.ValidacionInforme;
public interface ValidacionInformeRepository {
 record Resumen(UUID expedienteId,UUID informeId,UUID versionId,int numeroVersion,String nombreInforme,String docenteNombre,Instant conformeEn,Instant validadaEn){}
 Optional<ValidacionInforme> buscar(UUID version,UUID escuela);
 List<Resumen> listar(UUID escuela,boolean secretaria,int limite,int offset);
 void guardar(ValidacionInforme validacion);
}
