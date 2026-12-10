package pe.edu.untels.practia.identidad;
import java.util.*;
import java.nio.file.Path;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import com.nimbusds.jose.jwk.*;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.untels.practia.identidad.domain.repository.CuentaAccesoRepository;
import pe.edu.untels.practia.identidad.domain.model.CuentaAcceso;
import pe.edu.untels.practia.identidad.infrastructure.security.IdentityKeys;
import pe.edu.untels.practia.identidad.application.usecase.LoginUseCase;
class LoginUseCaseTest {
    @TempDir Path temp;
    @Test void loginEmiteTokenVerificableSinExponerClavePrivada() throws Exception {
        var keys=new IdentityKeys(temp.toString());
        var passwords=new BCryptPasswordEncoder();
        var id=UUID.randomUUID();var escuela=UUID.randomUUID();
        CuentaAccesoRepository users=email -> Optional.of(new CuentaAcceso(id,passwords.encode("clave-de-prueba"),"Docente","DOCENTE",escuela,true));
        var encoder=new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(keys.key())));
        var login=new LoginUseCase(users,passwords,encoder,"practia",30);
        var result=login.execute("docente@practia.local","clave-de-prueba");
        var decoder=NimbusJwtDecoder.withPublicKey(keys.publicKey()).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("practia"));
        var jwt=decoder.decode((String)result.get("accessToken"));
        assertEquals(id.toString(),jwt.getSubject());assertEquals(List.of("DOCENTE"),jwt.getClaimAsStringList("roles"));
        assertEquals(escuela.toString(),jwt.getClaimAsString("escuela_id"));
        assertFalse(keys.key().toPublicJWK().toJSONObject().containsKey("d"));
        var reloaded=new IdentityKeys(temp.toString());assertEquals(keys.publicKey(),reloaded.publicKey());
        var foreign=new IdentityKeys(temp.resolve("foreign").toString());
        var foreignDecoder=NimbusJwtDecoder.withPublicKey(foreign.publicKey()).build();
        assertThrows(JwtException.class,()->foreignDecoder.decode((String)result.get("accessToken")));
    }
    @Test void credencialesInvalidasNoEmitenToken() {
        CuentaAccesoRepository users=email -> Optional.empty();
        var passwords=new BCryptPasswordEncoder();
        JwtEncoder encoder=params -> { throw new AssertionError("No debe emitirse token"); };
        
        var login=new LoginUseCase(users,passwords,encoder,"practia",30);
        var exception=assertThrows(ResponseStatusException.class,()->login.execute("nadie@practia.local","incorrecta"));
        assertEquals(401,exception.getStatusCode().value());
    }
}
