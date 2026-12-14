package pe.edu.untels.practia.evaluacion.domain.model;
import java.util.UUID;import java.time.Instant;
public record RemisionSubsanacion(UUID id,UUID subsanacionId,UUID versionId,UUID informeId,UUID escuelaId,UUID docenteId,String destino,UUID actorId,Instant remitidaEn,String nota,String huella) {}
