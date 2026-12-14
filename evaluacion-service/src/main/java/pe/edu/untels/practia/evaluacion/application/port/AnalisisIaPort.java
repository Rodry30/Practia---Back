package pe.edu.untels.practia.evaluacion.application.port;
import java.util.*;import java.time.Instant;
public interface AnalisisIaPort {
 record Configuracion(boolean disponible,String proveedor,String modelo,String criterios,String criteriosVersion){}
 record Hallazgo(UUID id,String criterio,String sugerencia,String referencia){}
 record Analisis(UUID id,UUID informeId,UUID versionId,int numeroVersion,String nombreInforme,String sha256Origen,String estado,String proveedor,String modelo,String criteriosVersion,String promptVersion,int intentos,String error,Instant creadoEn,Instant finalizadoEn,List<Hallazgo> hallazgos){}
 Configuracion configuracion(String token);
 List<Analisis> listar(UUID informe,String token);
 Analisis consultar(UUID id,String token);
 Analisis solicitar(UUID id,UUID informe,UUID version,boolean confirmado,String token);
 Analisis reintentar(UUID id,String token);
}
