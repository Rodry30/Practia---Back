package pe.edu.untels.practia.expedientes.infrastructure.storage;
import java.util.UUID;
import java.io.*;
import java.nio.file.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import pe.edu.untels.practia.expedientes.application.port.ArchivoSolicitudPort;
import pe.edu.untels.practia.expedientes.application.usecase.SolicitudException;
@Component public class VolumenArchivoSolicitudAdapter implements ArchivoSolicitudPort {
 private final Path base;
 public VolumenArchivoSolicitudAdapter(@Value("${practia.storage.root}") String root){base=Path.of(root).toAbsolutePath().normalize().resolve("solicitudes");}
 private Path raiz()throws IOException{Files.createDirectories(base);return base.toRealPath();}
 public String guardar(UUID expediente,UUID documento,byte[] bytes){
  try{Path root=raiz(),dir=root.resolve(expediente.toString());Files.createDirectories(dir);
   if(!dir.toRealPath().startsWith(root))throw new IOException("Directorio externo");
   Path target=dir.resolve(documento+".pdf");Files.write(target,bytes,StandardOpenOption.CREATE_NEW);
   return expediente+"/"+documento+".pdf";
  }catch(IOException e){throw new SolicitudException(503,"ALMACENAMIENTO_NO_DISPONIBLE","No pudimos guardar los documentos. Reintenta el mismo envío.");}
 }
 public InputStream abrir(String referencia){
  try{Path root=raiz(),rel=Path.of(referencia);if(rel.isAbsolute())throw new IOException();
   Path p=root.resolve(rel).normalize();if(!p.startsWith(root)||!p.toRealPath().startsWith(root)||!Files.isRegularFile(p))throw new IOException();
   return Files.newInputStream(p);
  }catch(IOException|InvalidPathException e){throw new SolicitudException(404,"DOCUMENTO_NO_DISPONIBLE","El documento no está disponible.");}
 }
 public void eliminarEnvioRevertido(UUID expediente){
  try{Path root=raiz(),dir=root.resolve(expediente.toString());if(!Files.exists(dir)||!dir.toRealPath().startsWith(root))return;
   try(var entries=Files.list(dir)){for(Path p:entries.toList())Files.deleteIfExists(p);}Files.deleteIfExists(dir);
  }catch(IOException e){System.getLogger(getClass().getName()).log(System.Logger.Level.WARNING,"Limpieza de adjuntos revertidos pendiente para {0}",expediente);}
 }
}
