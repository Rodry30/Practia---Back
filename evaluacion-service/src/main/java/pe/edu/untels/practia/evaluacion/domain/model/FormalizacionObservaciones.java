package pe.edu.untels.practia.evaluacion.domain.model;
import java.util.UUID;
import java.time.Instant;
public record FormalizacionObservaciones(UUID id,UUID revisionId,UUID versionId,UUID informeId,
 UUID expedienteId,UUID escuelaId,UUID comisionId,Instant formalizadaEn,String observacionComision,
 String observacionesDocente,String nombrePdf,long tamanio,String sha256,String huella) {}
