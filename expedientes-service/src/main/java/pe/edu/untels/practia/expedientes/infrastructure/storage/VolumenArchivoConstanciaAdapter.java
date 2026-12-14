package pe.edu.untels.practia.expedientes.infrastructure.storage;
import java.util.UUID;import java.nio.file.*;import java.io.IOException;import org.springframework.beans.factory.annotation.Value;import org.springframework.stereotype.Component;import pe.edu.untels.practia.expedientes.application.port.ArchivoConstanciaPort;import pe.edu.untels.practia.expedientes.application.usecase.SolicitudException;
@Component public class VolumenArchivoConstanciaAdapter implements ArchivoConstanciaPort {
 private final Path base;public VolumenArchivoConstanciaAdapter(@Value("${practia.storage.root}") String root){base=Path.of(root).toAbsolutePath().normalize().resolve("constancias");}
 private Path raiz()throws IOException{Files.createDirectories(base);return base.toRealPath();}
 private Path resolver(String ref)throws IOException{Path root=raiz(),p=root.resolve(ref).normalize();if(Path.of(ref).isAbsolute()||!p.startsWith(root)||!p.toRealPath().startsWith(root))throw new IOException("Referencia inválida");return p;}
 private SolicitudException fallo(){return new SolicitudException(503,"CONSTANCIA_NO_DISPONIBLE","No pudimos acceder al PDF de la constancia. Reintenta en unos momentos.");}
 public String guardar(UUID expediente,UUID constancia,byte[] pdf){Path p=null;boolean creado=false;try{Path root=raiz(),dir=root.resolve(expediente.toString());Files.createDirectories(dir);if(!dir.toRealPath().startsWith(root))throw new IOException();p=dir.resolve(constancia+".pdf");try(var out=Files.newOutputStream(p,StandardOpenOption.CREATE_NEW,StandardOpenOption.WRITE)){creado=true;out.write(pdf);}return expediente+"/"+constancia+".pdf";}catch(IOException ex){if(creado)try{Files.deleteIfExists(p);}catch(IOException ignored){}throw fallo();}}
 public byte[] leer(String ref){try(var in=Files.newInputStream(resolver(ref))){var b=in.readNBytes(10*1024*1024+1);if(b.length>10*1024*1024)throw fallo();return b;}catch(IOException|InvalidPathException ex){throw fallo();}}
 public void eliminar(String ref){try{Files.deleteIfExists(resolver(ref));}catch(IOException|InvalidPathException ex){throw fallo();}}
}
