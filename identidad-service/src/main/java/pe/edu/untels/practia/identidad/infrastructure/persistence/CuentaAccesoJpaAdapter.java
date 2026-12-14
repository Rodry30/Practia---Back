package pe.edu.untels.practia.identidad.infrastructure.persistence;
import java.util.Optional;
import org.springframework.stereotype.Repository;
import pe.edu.untels.practia.identidad.domain.model.CuentaAcceso;
import pe.edu.untels.practia.identidad.domain.repository.CuentaAccesoRepository;
@Repository
public class CuentaAccesoJpaAdapter implements CuentaAccesoRepository {
 private final UsuarioJpaRepository users;
 public CuentaAccesoJpaAdapter(UsuarioJpaRepository users) { this.users=users; }
 @Override public Optional<CuentaAcceso> findByEmailIgnoreCase(String email) {
  return users.findByEmailIgnoreCase(email).map(u->new CuentaAcceso(u.id,u.passwordHash,u.nombre,u.rol,u.escuelaId,u.activo,u.versionToken,u.cambiarPassword));
 }
}
