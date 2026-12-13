package pe.edu.untels.practia.evaluacion.domain.model;
import java.util.UUID;
import java.time.Instant;
public record EnvioInforme(UUID id,UUID informeId,UUID expedienteId,UUID escuelaId,UUID docenteId,
  UUID asignacionId,UUID versionId,UUID documentoOrigenId,UUID comisionId,Instant enviadoEn,
  String nombre,long tamanio,String sha256,String ruta,String estado) {}
