package pe.edu.untels.practia.evaluacion.domain.model;
import java.util.UUID;
import java.time.Instant;
public record EnvioInforme(UUID id,UUID informeId,UUID expedienteId,UUID escuelaId,UUID docenteId,
  UUID asignacionId,UUID versionId,UUID documentoOrigenId,UUID comisionId,Instant enviadoEn,
  String nombre,long tamanio,String sha256,String ruta,String estado,int numeroVersion) {
 public EnvioInforme(UUID id,UUID informeId,UUID expedienteId,UUID escuelaId,UUID docenteId,UUID asignacionId,UUID versionId,UUID documentoOrigenId,UUID comisionId,Instant enviadoEn,String nombre,long tamanio,String sha256,String ruta,String estado){this(id,informeId,expedienteId,escuelaId,docenteId,asignacionId,versionId,documentoOrigenId,comisionId,enviadoEn,nombre,tamanio,sha256,ruta,estado,1);}
}
