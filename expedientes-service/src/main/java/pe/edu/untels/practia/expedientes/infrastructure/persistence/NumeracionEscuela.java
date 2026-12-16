package pe.edu.untels.practia.expedientes.infrastructure.persistence;
import java.time.*;import java.util.UUID;import org.springframework.stereotype.Service;import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.transaction.annotation.Transactional;
@Service public class NumeracionEscuela {
 private final JdbcTemplate jdbc;public NumeracionEscuela(JdbcTemplate j){jdbc=j;}
 @Transactional public String siguiente(UUID escuela){int anio=Year.now(ZoneId.of("America/Lima")).getValue();jdbc.update("INSERT INTO serie_tramite_escuela(escuela_id) VALUES(?) ON CONFLICT(escuela_id) DO NOTHING",escuela);String codigo=jdbc.queryForObject("SELECT codigo FROM serie_tramite_escuela WHERE escuela_id=?",String.class,escuela);Long n=jdbc.queryForObject("INSERT INTO correlativo_tramite_escuela(escuela_id,anio,ultimo) VALUES(?,?,1) ON CONFLICT(escuela_id,anio) DO UPDATE SET ultimo=correlativo_tramite_escuela.ultimo+1 RETURNING ultimo",Long.class,escuela,anio);return codigo+"-"+anio+"-"+String.format(java.util.Locale.ROOT,"%06d",n);}
}
