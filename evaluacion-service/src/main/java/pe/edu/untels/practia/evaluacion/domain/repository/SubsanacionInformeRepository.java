package pe.edu.untels.practia.evaluacion.domain.repository;
import java.util.*;import java.time.Instant;import pe.edu.untels.practia.evaluacion.domain.model.SubsanacionInforme;
public interface SubsanacionInformeRepository {
 record Informe(UUID id,UUID expedienteId,UUID escuelaId,UUID estudianteId,UUID docenteId,String docenteNombre,String estado){}
 record Version(UUID id,UUID informeId,int numero,String nombre,long tamanio,String sha256,String ruta,Instant creadaEn){}
 Optional<Informe> informe(UUID expediente,UUID escuela,UUID estudiante);
 Optional<SubsanacionInforme> buscar(UUID comunicacion,UUID informe);
 Optional<Version> version(UUID id,UUID informe);
 List<Version> versiones(UUID informe);
 int siguienteNumero(UUID informe);
 void bloquear(UUID expediente,UUID escuela);
 void guardar(SubsanacionInforme subsanacion,Version version);
}
