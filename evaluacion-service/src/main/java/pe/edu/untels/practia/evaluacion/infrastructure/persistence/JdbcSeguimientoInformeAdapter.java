package pe.edu.untels.practia.evaluacion.infrastructure.persistence;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import pe.edu.untels.practia.evaluacion.application.port.SeguimientoInformePort;
@Repository
public class JdbcSeguimientoInformeAdapter implements SeguimientoInformePort {
    private final JdbcTemplate jdbc;
    public JdbcSeguimientoInformeAdapter(JdbcTemplate j){jdbc=j;}
    public Optional<Informe> propio(UUID expediente,UUID estudiante,UUID escuela){return jdbc.query("SELECT i.id,i.estado,a.docente_nombre FROM informe i JOIN asignacion_calificador a ON a.informe_id=i.id WHERE i.expediente_id=? AND i.estudiante_id=? AND i.escuela_id=?",(r,n)->new Informe(r.getObject("id",UUID.class),r.getString("estado"),r.getString("docente_nombre")),expediente,estudiante,escuela).stream().findFirst();}
    public List<Hito> historial(UUID informe,int limite){return jdbc.query("SELECT id,estado_nuevo,creado_en FROM historial_informe WHERE informe_id=? ORDER BY creado_en DESC,id DESC LIMIT ?",(r,n)->new Hito(r.getObject("id",UUID.class),r.getString("estado_nuevo"),r.getTimestamp("creado_en").toInstant()),informe,limite);}
}
