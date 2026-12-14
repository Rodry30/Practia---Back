package pe.edu.untels.practia.expedientes.infrastructure.persistence;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import pe.edu.untels.practia.expedientes.application.port.SeguimientoSolicitudPort;
@Repository
public class JdbcSeguimientoSolicitudAdapter implements SeguimientoSolicitudPort {
    private final JdbcTemplate jdbc;
    public JdbcSeguimientoSolicitudAdapter(JdbcTemplate jdbc){this.jdbc=jdbc;}
    public List<Resumen> listar(UUID estudiante,UUID escuela,int limite,int offset){
        return jdbc.query("SELECT id,numero,asunto,estado,creado_en FROM expediente WHERE estudiante_id=? AND escuela_id=? AND clave_envio IS NOT NULL ORDER BY creado_en DESC,id DESC LIMIT ? OFFSET ?",(r,n)->new Resumen(r.getObject("id",UUID.class),r.getString("numero"),r.getString("asunto"),r.getString("estado"),r.getTimestamp("creado_en").toInstant()),estudiante,escuela,limite,offset);
    }
    public List<Hito> historial(UUID expediente,UUID estudiante,UUID escuela,int limite){
        return jdbc.query("SELECT h.id,h.estado_nuevo,h.creado_en FROM historial_expediente h JOIN expediente e ON e.id=h.expediente_id WHERE e.id=? AND e.estudiante_id=? AND e.escuela_id=? ORDER BY h.creado_en DESC,h.id DESC LIMIT ?",(r,n)->new Hito(r.getObject("id",UUID.class),r.getString("estado_nuevo"),r.getTimestamp("creado_en").toInstant()),expediente,estudiante,escuela,limite);
    }
}
