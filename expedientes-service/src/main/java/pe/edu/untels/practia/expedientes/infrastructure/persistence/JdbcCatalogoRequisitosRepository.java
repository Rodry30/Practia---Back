package pe.edu.untels.practia.expedientes.infrastructure.persistence;
import java.util.*;
import pe.edu.untels.practia.expedientes.infrastructure.config.CatalogoEscuelaProvisioner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.untels.practia.expedientes.domain.model.*;
import pe.edu.untels.practia.expedientes.domain.repository.CatalogoRequisitosRepository;
@Repository
public class JdbcCatalogoRequisitosRepository implements CatalogoRequisitosRepository {
    private final JdbcTemplate jdbc;
    private final CatalogoEscuelaProvisioner escuelas;
    public JdbcCatalogoRequisitosRepository(JdbcTemplate jdbc,CatalogoEscuelaProvisioner escuelas) {this.jdbc=jdbc;this.escuelas=escuelas;}
    @Override @Transactional
    public Optional<CatalogoRequisitos> buscarPorEscuela(UUID escuelaId) {
        escuelas.asegurar(escuelaId);
        var catalogos=jdbc.query("SELECT * FROM catalogo_requisitos WHERE escuela_id=?",(rs,n)->new CatalogoRequisitos(rs.getObject("id",UUID.class),rs.getObject("escuela_id",UUID.class),rs.getString("escuela_nombre"),rs.getString("version"),CatalogoRequisitos.Estado.valueOf(rs.getString("estado")),rs.getString("fuente"),rs.getTimestamp("actualizado_en").toInstant(),List.of()),escuelaId);
        if(catalogos.isEmpty())return Optional.empty();
        var c=catalogos.getFirst();
        var requisitos=jdbc.query("SELECT * FROM requisito_documental WHERE catalogo_id=? AND activo ORDER BY orden",(rs,n)->new RequisitoDocumental(rs.getObject("id",UUID.class),rs.getString("codigo"),rs.getString("nombre"),rs.getString("descripcion"),rs.getInt("orden"),rs.getString("formato_referencia"),rs.getString("formato_nombre")),c.id());
        return Optional.of(new CatalogoRequisitos(c.id(),c.escuelaId(),c.escuelaNombre(),c.version(),c.estado(),c.fuente(),c.actualizadoEn(),requisitos));
    }
}
