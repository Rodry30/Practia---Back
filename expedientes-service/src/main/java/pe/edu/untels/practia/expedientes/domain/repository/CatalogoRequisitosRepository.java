package pe.edu.untels.practia.expedientes.domain.repository;
import java.util.Optional;
import java.util.UUID;
import pe.edu.untels.practia.expedientes.domain.model.CatalogoRequisitos;
public interface CatalogoRequisitosRepository { Optional<CatalogoRequisitos> buscarPorEscuela(UUID escuelaId); }
