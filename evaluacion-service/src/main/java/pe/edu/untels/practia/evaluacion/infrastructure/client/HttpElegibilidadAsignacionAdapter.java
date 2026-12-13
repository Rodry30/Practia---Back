package pe.edu.untels.practia.evaluacion.infrastructure.client;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import pe.edu.untels.practia.evaluacion.application.port.ElegibilidadAsignacionPort;
import pe.edu.untels.practia.evaluacion.application.usecase.AsignacionException;
@Component public class HttpElegibilidadAsignacionAdapter implements ElegibilidadAsignacionPort {
 private final RestClient expedientes,identidad;
 public HttpElegibilidadAsignacionAdapter(@Value("${practia.clients.expedientes}") String e,@Value("${practia.clients.identidad}") String i){var factory=new SimpleClientHttpRequestFactory();factory.setConnectTimeout(3000);factory.setReadTimeout(5000);expedientes=RestClient.builder().baseUrl(e).requestFactory(factory).build();identidad=RestClient.builder().baseUrl(i).requestFactory(factory).build();}
 private Map<?,?> get(RestClient client,String path,UUID id,String token,String codigo){try{
  var body=client.get().uri(path,id).headers(h->h.setBearerAuth(token)).retrieve().onStatus(s->s.isError(),(req,res)->{int status=res.getStatusCode().value();if(status==401||status==403)throw new AsignacionException(status,"SIN_ACCESO","No fue posible autorizar la consulta.");if(status==404)throw new AsignacionException(404,codigo,"El expediente o docente no está disponible para esta Escuela.");throw new AsignacionException(503,"DEPENDENCIA_NO_DISPONIBLE","No pudimos verificar los datos. Reintenta en unos momentos.");}).body(Map.class);
  if(body==null)throw new IllegalArgumentException();return body;
 }catch(AsignacionException e){throw e;}catch(RestClientException|IllegalArgumentException e){throw new AsignacionException(503,"DEPENDENCIA_NO_DISPONIBLE","No pudimos verificar los datos. Reintenta en unos momentos.");}}
 private UUID uuid(Map<?,?> map,String key){return UUID.fromString((String)map.get(key));}
 public Expediente expediente(UUID id,String token){var b=get(expedientes,"/api/expedientes/comision/expedientes/{id}",id,token,"EXPEDIENTE_NO_DISPONIBLE");try{var s=(Map<?,?>)b.get("solicitud");var d=(Map<?,?>)b.get("derivacion");if(d==null)throw new AsignacionException(409,"EXPEDIENTE_NO_DERIVADO","El expediente debe estar derivado a la Comisión.");return new Expediente(uuid(s,"id"),uuid(b,"estudianteId"),uuid(d,"escuelaId"),uuid(d,"id"),((Number)b.get("version")).intValue(),(String)s.get("estado"));}catch(AsignacionException e){throw e;}catch(RuntimeException e){throw new AsignacionException(503,"RESPUESTA_NO_VALIDA","No pudimos verificar el expediente.");}}
 public Docente docente(UUID id,String token){var b=get(identidad,"/api/auth/docentes/{id}",id,token,"DOCENTE_NO_DISPONIBLE");try{return new Docente(uuid(b,"id"),(String)b.get("nombre"),uuid(b,"escuelaId"));}catch(RuntimeException e){throw new AsignacionException(503,"RESPUESTA_NO_VALIDA","No pudimos verificar al docente.");}}
}
