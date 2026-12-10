package pe.edu.untels.practia.identidad.domain.repository;
import java.util.Optional;
import pe.edu.untels.practia.identidad.domain.model.CuentaAcceso;
public interface CuentaAccesoRepository { Optional<CuentaAcceso> findByEmailIgnoreCase(String email); }
