package pe.edu.untels.practia.expedientes.application.dto;
import java.util.*;
import java.time.Instant;
import pe.edu.untels.practia.expedientes.domain.model.SolicitudConstancia;
public record SolicitudRecibidaDto(UUID id,String numero,String estado,Instant presentadoEn,String asunto,
 String politicaVersion,List<DocumentoDto> documentos) {
 public record DocumentoDto(UUID id,String tipo,String nombre,long tamanio,String sha256) {}
 public static SolicitudRecibidaDto desde(SolicitudConstancia s){return new SolicitudRecibidaDto(s.id(),s.numero(),s.estado(),s.presentadoEn(),s.asunto(),s.politicaVersion(),s.documentos().stream().map(d->new DocumentoDto(d.id(),d.tipo(),d.nombre(),d.tamanio(),d.sha256())).toList());}
}
