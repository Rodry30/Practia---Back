package pe.edu.untels.practia.expedientes.domain.model;
import java.util.*;
import java.time.Instant;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
public record RevisionAdministrativa(UUID id,UUID expedienteId,UUID secretariaId,String resultado,Instant creadoEn,String huella,List<Item> items) {
 public RevisionAdministrativa {items=List.copyOf(items);}
 public record Item(UUID documentoId,Boolean conforme,String observacion) {}
 public static RevisionAdministrativa crear(UUID id,UUID expedienteId,UUID actor,int version,List<UUID> documentos,List<Item> items){
  if(id==null||items==null||documentos.isEmpty()||items.size()!=documentos.size())throw new IllegalArgumentException("Revisa todos los documentos del expediente.");
  Set<UUID> ids=new HashSet<>();var limpios=new ArrayList<Item>();
  for(var item:items){
   if(item==null||item.documentoId()==null||item.conforme()==null||!ids.add(item.documentoId())||!documentos.contains(item.documentoId()))throw new IllegalArgumentException("Cada documento debe revisarse una sola vez y pertenecer al expediente.");
   String nota=item.observacion()==null?"":item.observacion().trim();
   if(nota.length()>1500||(!item.conforme()&&nota.isBlank()))throw new IllegalArgumentException("Explica el motivo de cada documento no conforme (hasta 1500 caracteres).");
   limpios.add(new Item(item.documentoId(),item.conforme(),nota));
  }
  limpios.sort(Comparator.comparing(i->i.documentoId().toString()));
  StringBuilder canonical=new StringBuilder(expedienteId+":"+actor+":"+version);
  for(var i:limpios)canonical.append(':').append(i.documentoId()).append(':').append(i.conforme()).append(':').append(i.observacion().length()).append(':').append(i.observacion());
  String hash;try{hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(canonical.toString().getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}
  return new RevisionAdministrativa(id,expedienteId,actor,limpios.stream().allMatch(Item::conforme)?"CONFORME":"RECHAZADO",Instant.now(),hash,limpios);
 }
 public String estadoDestino(){return resultado.equals("CONFORME")?"REQUISITOS_CONFORMES":"RECHAZADO";}
}
