package pe.edu.untels.practia.evaluacion.infrastructure.client;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import pe.edu.untels.practia.evaluacion.application.port.InformeOrigenPort;
import pe.edu.untels.practia.evaluacion.application.usecase.*;
@Component public class HttpInformeOrigenAdapter implements InformeOrigenPort {
 private final RestClient client;
 public HttpInformeOrigenAdapter(@Value("${practia.clients.expedientes}") String url){var f=new SimpleClientHttpRequestFactory();f.setConnectTimeout(3000);f.setReadTimeout(10000);client=RestClient.builder().baseUrl(url).requestFactory(f).build();}
 private AsignacionException dependencia(){return new AsignacionException(503,"ORIGEN_NO_DISPONIBLE","No pudimos consultar el informe original. Reintenta en unos momentos.");}
 private void comprobar(int status){if(status==401||status==403)throw new AsignacionException(status,"SIN_ACCESO","No fue posible autorizar la consulta del informe.");if(status==404)throw new AsignacionException(404,"ORIGEN_NO_DISPONIBLE","El documento no está disponible para tu Escuela.");if(status>=400)throw dependencia();}
 public Fuente consultar(UUID exp,String token){try{
  var b=client.get().uri("/api/expedientes/comision/expedientes/{id}",exp).headers(h->h.setBearerAuth(token)).retrieve().onStatus(s->s.isError(),(q,r)->comprobar(r.getStatusCode().value())).body(Map.class);
  var s=(Map<?,?>)b.get("solicitud");var d=(Map<?,?>)b.get("derivacion");
  if(!exp.toString().equals(s.get("id")))throw dependencia();
  var docs=((List<?>)s.get("documentos")).stream().map(x->(Map<?,?>)x).filter(x->"RQ-03".equals(x.get("tipo"))).toList();
  if(docs.size()!=1)throw new AsignacionException(409,"SIN_INFORME","El expediente debe contener un único primer entregable del informe de prácticas (RQ-03)." );
  var doc=docs.getFirst();return new Fuente(UUID.fromString((String)doc.get("id")),(String)doc.get("nombre"),((Number)doc.get("tamanio")).longValue(),(String)doc.get("sha256"),UUID.fromString((String)d.get("escuelaId")),UUID.fromString((String)d.get("id")),((Number)b.get("version")).intValue(),(String)s.get("estado"));
 }catch(AsignacionException e){throw e;}catch(RuntimeException e){throw dependencia();}}
 public byte[] descargar(UUID exp,UUID doc,String token){try{return client.get().uri("/api/expedientes/comision/expedientes/{exp}/documentos/{doc}",exp,doc).headers(h->h.setBearerAuth(token)).exchange((q,r)->{comprobar(r.getStatusCode().value());var b=r.getBody().readNBytes(EnviarInformeUseCase.MAX_BYTES+1);if(b.length>EnviarInformeUseCase.MAX_BYTES)throw new AsignacionException(409,"ARCHIVO_EXCESIVO","El informe supera el tamaño permitido.");return b;});}catch(AsignacionException e){throw e;}catch(RestClientException e){throw dependencia();}}
}
