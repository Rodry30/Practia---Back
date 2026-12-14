package pe.edu.untels.practia.evaluacion.domain.model;
import java.util.UUID;import java.time.Instant;
public record ValidacionInforme(UUID id,UUID revisionId,UUID versionId,UUID informeId,UUID expedienteId,UUID escuelaId,UUID comisionId,UUID docenteId,Instant validadaEn,String comentario,String nombrePdf,String ruta,long tamanio,String sha256,String sha256Origen,boolean firmaDeclarada,String huella) {}
