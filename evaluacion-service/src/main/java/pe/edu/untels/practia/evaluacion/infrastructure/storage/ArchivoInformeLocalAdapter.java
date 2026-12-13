package pe.edu.untels.practia.evaluacion.infrastructure.storage;
import java.nio.file.*;
import java.io.IOException;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import pe.edu.untels.practia.evaluacion.application.port.ArchivoInformePort;
import pe.edu.untels.practia.evaluacion.application.usecase.*;
@Component public class ArchivoInformeLocalAdapter implements ArchivoInformePort {
 private final Path root;
 public ArchivoInformeLocalAdapter(@Value("${practia.storage.root}") String root){this.root=Path.of(root).toAbsolutePath().normalize();}
 private Path resolver(String ref){Path p=root.resolve(ref).normalize();if(!p.startsWith(root))throw new IllegalArgumentException("Referencia de archivo inválida");return p;}
 private AsignacionException fallo(){return new AsignacionException(503,"ARCHIVO_NO_DISPONIBLE","No pudimos acceder al archivo del informe. Reintenta en unos momentos.");}
 public String guardar(UUID informe,UUID version,byte[] bytes){String ref="informes/"+informe+"/"+version+".pdf";Path p=resolver(ref);boolean creado=false;try{Files.createDirectories(p.getParent());try(var out=Files.newOutputStream(p,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE)){creado=true;out.write(bytes);}return ref;}catch(IOException e){if(creado)try{Files.deleteIfExists(p);}catch(IOException cleanup){e.addSuppressed(cleanup);}throw fallo();}}
 public byte[] leer(String ref){try(var in=Files.newInputStream(resolver(ref))){var b=in.readNBytes(EnviarInformeUseCase.MAX_BYTES+1);if(b.length>EnviarInformeUseCase.MAX_BYTES)throw fallo();return b;}catch(IOException e){throw fallo();}}
 public void eliminar(String ref){try{Files.deleteIfExists(resolver(ref));}catch(IOException e){throw fallo();}}
}
