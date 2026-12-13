package pe.edu.untels.practia.expedientes.domain.model;
import java.util.*;
import java.time.Instant;
public record SolicitudConstancia(UUID id,String numero,UUID estudianteId,UUID escuelaId,
 String estado,Instant presentadoEn,String asunto,String politicaVersion,UUID claveEnvio,
 String huella,List<Documento> documentos) {
 public SolicitudConstancia { documentos=List.copyOf(documentos); }
 public record Documento(UUID id,String tipo,String nombre,long tamanio,String sha256,String archivoRef) {}
 public record Politica(UUID escuelaId,String version,String fuente,boolean confirmadoInstitucionalmente,List<String> tiposRequeridos) {
  public Politica { tiposRequeridos=List.copyOf(tiposRequeridos); }
 }
 public static void validarAdjuntos(List<String> tipos,Politica politica) {
  if(tipos==null||tipos.size()!=politica.tiposRequeridos().size()
    ||new HashSet<>(tipos).size()!=tipos.size()||!new HashSet<>(tipos).equals(new HashSet<>(politica.tiposRequeridos())))
    throw new IllegalArgumentException("Adjunta una vez cada uno de los seis requisitos de la lista vigente.");
 }
}
