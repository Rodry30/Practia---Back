package pe.edu.untels.practia.expedientes.infrastructure.storage;
import java.io.IOException;
import java.nio.file.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import pe.edu.untels.practia.expedientes.application.port.ArchivoFormatoPort;
import pe.edu.untels.practia.expedientes.application.usecase.ConsultaCatalogoException;
import static pe.edu.untels.practia.expedientes.application.usecase.ConsultaCatalogoException.Tipo.*;
@Component
public class VolumenArchivoFormatoAdapter implements ArchivoFormatoPort {
    private final Path base;
    public VolumenArchivoFormatoAdapter(@Value("${practia.storage.root}") String root) throws IOException {
        base=Path.of(root).toAbsolutePath().normalize().resolve("formatos");Files.createDirectories(base);
    }
    private Path resolver(String referencia) throws IOException {
        if(referencia==null||referencia.isBlank()||referencia.contains("\\")||referencia.contains(":"))return null;
        var rel=Path.of(referencia);
        if(rel.isAbsolute())return null;
        var path=base.resolve(rel).normalize();
        if(!path.startsWith(base)||!Files.isRegularFile(path))return null;
        var real=path.toRealPath();
        return real.startsWith(base.toRealPath())?real:null;
    }
    @Override public boolean disponible(String referencia) {
        try {return resolver(referencia)!=null;}catch(IOException|InvalidPathException|SecurityException e){return false;}
    }
    @Override public ArchivoFormato abrir(String referencia,String nombre) {
        try {
            var path=resolver(referencia);
            if(path==null)throw new ConsultaCatalogoException(FORMATO_NO_DISPONIBLE,"El formato no está disponible.");
            return new ArchivoFormato(nombre,Files.size(path),Files.newInputStream(path));
        }catch(IOException|InvalidPathException e){throw new ConsultaCatalogoException(LECTURA_NO_DISPONIBLE,"No se pudo leer el formato. Intenta nuevamente.");}
    }
}
