package pe.edu.untels.practia.expedientes.domain.model;
import java.util.*;
import java.time.Instant;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
public record DerivacionComision(UUID id,UUID expedienteId,UUID revisionAdministrativaId,UUID escuelaId,UUID secretariaId,String observacion,Instant creadoEn,String huella) {
 public static DerivacionComision crear(UUID id,UUID expediente,UUID revision,UUID escuela,UUID actor,int version,String nota){
  if(id==null||version<0)throw new IllegalArgumentException("La derivación necesita identificador y versión válidos.");
  String observacion=nota==null?"":nota.trim();if(observacion.length()>1000)throw new IllegalArgumentException("La observación admite hasta 1000 caracteres.");
  String data=expediente+":"+revision+":"+escuela+":"+actor+":"+version+":"+observacion.length()+":"+observacion;
  try{return new DerivacionComision(id,expediente,revision,escuela,actor,observacion,Instant.now(),HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data.getBytes(StandardCharsets.UTF_8))));}catch(java.security.NoSuchAlgorithmException e){throw new IllegalStateException(e);}
 }
 public static boolean revisionCompletaConforme(SolicitudConstancia s,RevisionAdministrativa r){
  if(r==null||!r.expedienteId().equals(s.id())||!"CONFORME".equals(r.resultado())||s.documentos().isEmpty()||r.items().size()!=s.documentos().size())return false;
  var ids=new HashSet<>(s.documentos().stream().map(SolicitudConstancia.Documento::id).toList());
  var revisados=new HashSet<UUID>();
  return r.items().stream().allMatch(i->Boolean.TRUE.equals(i.conforme())&&revisados.add(i.documentoId())&&ids.contains(i.documentoId()))&&revisados.equals(ids);
 }
}
