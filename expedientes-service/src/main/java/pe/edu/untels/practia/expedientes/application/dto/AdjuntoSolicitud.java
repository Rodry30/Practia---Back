package pe.edu.untels.practia.expedientes.application.dto;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.security.MessageDigest;
import pe.edu.untels.practia.expedientes.application.usecase.SolicitudException;
public record AdjuntoSolicitud(String tipo,String nombre,byte[] contenido) {
 public AdjuntoSolicitud { contenido=contenido.clone(); }
 @Override public byte[] contenido(){return contenido.clone();}
 public static AdjuntoSolicitud pdf(String tipo,String nombre,byte[] bytes) {
  if(bytes==null||bytes.length==0)throw new SolicitudException(400,"ARCHIVO_VACIO","Todos los adjuntos deben tener contenido.");
  if(bytes.length>10*1024*1024)throw new SolicitudException(413,"ARCHIVO_GRANDE","Cada PDF puede ocupar hasta 10 MB.");
  if(nombre==null||!nombre.toLowerCase(Locale.ROOT).endsWith(".pdf")||bytes.length<12
    ||!new String(bytes,0,5,StandardCharsets.US_ASCII).equals("%PDF-")
    ||!new String(bytes,Math.max(0,bytes.length-1024),Math.min(1024,bytes.length),StandardCharsets.ISO_8859_1).contains("%%EOF"))
    throw new SolicitudException(415,"FORMATO_NO_ADMITIDO","Adjunta archivos PDF con extensión y firma de PDF válidas.");
  String seguro=nombre.replaceAll("[\\\\/\\p{Cntrl}\\\"]","_");
  if(seguro.length()>180)seguro=seguro.substring(0,176)+".pdf";
  return new AdjuntoSolicitud(tipo,seguro,bytes);
 }
 public String sha256(){return hash(contenido);}
 public static String hash(byte[] bytes){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}catch(Exception e){throw new IllegalStateException(e);}}
}
