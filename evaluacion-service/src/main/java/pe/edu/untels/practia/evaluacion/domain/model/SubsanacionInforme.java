package pe.edu.untels.practia.evaluacion.domain.model;
import java.util.UUID;import java.time.Instant;
public record SubsanacionInforme(UUID id,UUID comunicacionId,UUID informeId,UUID escuelaId,UUID estudianteId,UUID versionAnteriorId,UUID versionNuevaId,UUID docenteId,String docenteNombre,Instant presentadaEn,String comentario,String huella) {}
