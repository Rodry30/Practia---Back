package pe.edu.untels.practia.expedientes.application.port;
import java.util.UUID;import java.time.Instant;
public interface ValidacionParaConstanciaPort {
 record Validacion(UUID id,UUID expedienteId,UUID informeId,UUID versionId,int numeroVersion,UUID revisionId,UUID comisionId,UUID docenteId,Instant validadaEn,String nombreInforme,String nombreFirmado,long tamanio,boolean firmaDeclarada){}
 Validacion consultar(UUID expediente,String token);
 String verificarArchivo(Validacion validacion,String token);
}
