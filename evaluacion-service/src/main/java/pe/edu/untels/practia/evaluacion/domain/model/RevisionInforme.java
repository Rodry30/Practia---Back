package pe.edu.untels.practia.evaluacion.domain.model;
import java.util.UUID;
import java.time.Instant;
public record RevisionInforme(UUID id,UUID versionId,UUID docenteId,String observaciones,
 Instant creadaEn,String nombre,String ruta,long tamanio,String sha256,boolean firmaDeclarada,String huella) {}
