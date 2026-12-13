package pe.edu.untels.practia.evaluacion.domain.model;
import java.util.*;
import java.time.Instant;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
public record AsignacionCalificador(UUID id,UUID informeId,UUID expedienteId,UUID estudianteId,UUID escuelaId,UUID docenteId,String docenteNombre,UUID comisionId,UUID derivacionId,int versionExpediente,Instant creadoEn,String huella){
 public static String huella(UUID expediente,UUID actor,UUID docente,int version){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest((expediente+":"+actor+":"+docente+":"+version).getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
 public boolean mismoEnvio(UUID clave,UUID actor,UUID docente,int version){return id.equals(clave)&&comisionId.equals(actor)&&huella.equals(huella(expedienteId,actor,docente,version));}
}
