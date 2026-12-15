package pe.edu.untels.practia.notificaciones.application.usecase;
import java.util.*;import java.time.Instant;
import org.springframework.stereotype.Service;import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;import org.springframework.http.HttpStatus;
@Service public class NotificacionesService {
 private final JdbcTemplate jdbc;public NotificacionesService(JdbcTemplate j){jdbc=j;}
 public record Contexto(UUID usuario,UUID escuela,String rol){}
 public record Aviso(UUID id,String tipo,String titulo,String contenido,String destino,Instant creadoEn,Instant leidoEn){}
 public record Bandeja(List<Aviso> avisos,long noLeidas,int pagina,boolean hayMas){}
 private static final String VISIBLE="a.escuela_id=? AND a.rol=? AND (a.destinatario_id IS NULL OR a.destinatario_id=?)";
 public long noLeidas(Contexto c){return jdbc.queryForObject("SELECT count(*) FROM aviso_interno a WHERE "+VISIBLE+" AND NOT EXISTS(SELECT 1 FROM aviso_lectura l WHERE l.aviso_id=a.id AND l.usuario_id=?)",Long.class,c.escuela(),c.rol(),c.usuario(),c.usuario());}
 public Bandeja listar(Contexto c,int pagina,boolean soloNoLeidas){if(pagina<0||pagina>10000)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Página inválida.");
  var args=new ArrayList<Object>();args.add(c.usuario());args.add(c.escuela());args.add(c.rol());args.add(c.usuario());args.add(pagina*20);
  var rows=jdbc.query("SELECT a.*,l.leido_en FROM aviso_interno a LEFT JOIN aviso_lectura l ON l.aviso_id=a.id AND l.usuario_id=? WHERE "+VISIBLE+(soloNoLeidas?" AND l.aviso_id IS NULL":"")+" ORDER BY a.creado_en DESC,a.id DESC LIMIT 21 OFFSET ?",(r,n)->new Aviso(r.getObject("id",UUID.class),r.getString("tipo"),r.getString("titulo"),r.getString("contenido"),r.getString("destino"),r.getTimestamp("creado_en").toInstant(),r.getTimestamp("leido_en")==null?null:r.getTimestamp("leido_en").toInstant()),args.toArray());
  return new Bandeja(rows.stream().limit(20).toList(),noLeidas(c),pagina,rows.size()>20);
 }
 public void leer(Contexto c,UUID id){Integer visible=jdbc.queryForObject("SELECT count(*) FROM aviso_interno a WHERE a.id=? AND "+VISIBLE,Integer.class,id,c.escuela(),c.rol(),c.usuario());if(visible==null||visible!=1)throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Aviso no disponible para esta cuenta.");
  jdbc.update("INSERT INTO aviso_lectura(aviso_id,usuario_id) VALUES(?,?) ON CONFLICT DO NOTHING",id,c.usuario());
 }
 public void leerTodas(Contexto c){jdbc.update("INSERT INTO aviso_lectura(aviso_id,usuario_id) SELECT a.id,? FROM aviso_interno a WHERE "+VISIBLE+" ON CONFLICT DO NOTHING",c.usuario(),c.escuela(),c.rol(),c.usuario());}
}
