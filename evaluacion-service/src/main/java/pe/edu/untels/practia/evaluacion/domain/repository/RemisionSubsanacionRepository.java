package pe.edu.untels.practia.evaluacion.domain.repository;
import java.util.*;import pe.edu.untels.practia.evaluacion.domain.model.*;
public interface RemisionSubsanacionRepository {
 record Fuente(SubsanacionInforme subsanacion,UUID expedienteId,String estado,SubsanacionInformeRepository.Version version){}
 Optional<Fuente> ultima(UUID expediente,UUID escuela);
 List<Fuente> pendientes(UUID escuela,boolean docente,int limite,int offset);
 Optional<RemisionSubsanacion> buscar(UUID subsanacion,String destino);
 void guardar(RemisionSubsanacion remision,UUID expediente);
 List<SubsanacionInformeRepository.Version> versiones(UUID informe,boolean docente);
 boolean versionPermitida(UUID informe,UUID version,boolean docente);
}
