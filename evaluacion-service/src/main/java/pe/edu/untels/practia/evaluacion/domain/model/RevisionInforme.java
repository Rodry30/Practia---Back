package pe.edu.untels.practia.evaluacion.domain.model;
import java.util.UUID;
import java.time.Instant;
public record RevisionInforme(UUID id,UUID versionId,UUID docenteId,String observaciones,
 Instant creadaEn,String nombre,String ruta,long tamanio,String sha256,boolean firmaDeclarada,String huella,String resultado) {
 public RevisionInforme(UUID id,UUID versionId,UUID docenteId,String observaciones,Instant creadaEn,String nombre,String ruta,long tamanio,String sha256,boolean firmaDeclarada,String huella){this(id,versionId,docenteId,observaciones,creadaEn,nombre,ruta,tamanio,sha256,firmaDeclarada,huella,"OBSERVADO");}
}
