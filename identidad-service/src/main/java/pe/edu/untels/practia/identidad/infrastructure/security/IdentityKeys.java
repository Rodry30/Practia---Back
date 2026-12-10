package pe.edu.untels.practia.identidad.infrastructure.security;
import java.nio.file.*;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.*;
import com.nimbusds.jose.jwk.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
@Component
public class IdentityKeys {
    private final RSAKey key;
    public IdentityKeys(@Value("${practia.identity.key-directory}") String directory) throws Exception {
        Path dir = Path.of(directory); Files.createDirectories(dir);
        Path privateFile = dir.resolve("private.pkcs8");
        Path publicFile = dir.resolve("public.x509");
        if (!Files.exists(privateFile) && !Files.exists(publicFile)) {
            var generator = KeyPairGenerator.getInstance("RSA"); generator.initialize(3072);
            var pair = generator.generateKeyPair();
            Files.write(privateFile, pair.getPrivate().getEncoded(), StandardOpenOption.CREATE_NEW);
            Files.write(publicFile, pair.getPublic().getEncoded(), StandardOpenOption.CREATE_NEW);
            if (FileSystems.getDefault().supportedFileAttributeViews().contains("posix"))
                Files.setPosixFilePermissions(privateFile, java.nio.file.attribute.PosixFilePermissions.fromString("rw-------"));
        }
        var factory = KeyFactory.getInstance("RSA");
        var privateKey = (RSAPrivateKey) factory.generatePrivate(new PKCS8EncodedKeySpec(Files.readAllBytes(privateFile)));
        var publicKey = (RSAPublicKey) factory.generatePublic(new X509EncodedKeySpec(Files.readAllBytes(publicFile)));
        key = new RSAKey.Builder(publicKey).privateKey(privateKey).keyID("practia-local-v1").build();
    }
    public RSAKey key() { return key; }
    public RSAPublicKey publicKey() { try { return key.toRSAPublicKey(); } catch (com.nimbusds.jose.JOSEException e) { throw new IllegalStateException(e); } }
}
