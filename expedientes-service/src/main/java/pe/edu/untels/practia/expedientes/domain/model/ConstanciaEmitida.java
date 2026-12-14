package pe.edu.untels.practia.expedientes.domain.model;
import java.util.UUID;import java.time.Instant;
public record ConstanciaEmitida(UUID id,UUID expedienteId,String numero,UUID escuelaId,UUID estudianteId,UUID secretariaId,UUID validacionId,UUID informeId,UUID versionInformeId,int numeroVersionInforme,UUID revisionConformeId,UUID comisionId,UUID docenteId,Instant validadaEn,String hashInformeValidado,int versionExpedienteOrigen,String nombre,String ruta,long tamanio,String sha256,boolean firmaDeclarada,Instant emitidaEn,String huella) {}
