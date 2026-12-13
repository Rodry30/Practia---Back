package pe.edu.untels.practia.evaluacion.domain.model;
import java.util.UUID;import java.time.Instant;
public record ComunicacionObservaciones(UUID id,UUID formalizacionId,UUID escuelaId,UUID secretariaId,Instant comunicadaEn,String mensajeSecretaria,String huella) {}
