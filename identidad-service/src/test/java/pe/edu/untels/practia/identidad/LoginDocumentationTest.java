package pe.edu.untels.practia.identidad;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.server.ResponseStatusException;
import pe.edu.untels.practia.identidad.application.usecase.LoginUseCase;
import pe.edu.untels.practia.identidad.domain.model.CuentaAcceso;
import pe.edu.untels.practia.identidad.domain.repository.CuentaAccesoRepository;
import pe.edu.untels.practia.identidad.infrastructure.security.IdentityKeys;
import static org.junit.jupiter.api.Assertions.*;

/** Pruebas reproducibles para la documentación de CU00. Sin datos institucionales. */
class LoginDocumentationTest {
    @TempDir Path directory;
    private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();

    @ParameterizedTest
    @ValueSource(strings={"ESTUDIANTE","SECRETARIA","COMISION","DOCENTE"})
    void autenticaLosCuatroRolesConAlcanceDeEscuela(String role) throws Exception {
        var keys = new IdentityKeys(directory.toString());
        var id = UUID.randomUUID(); var school = UUID.randomUUID();
        CuentaAccesoRepository repository = email -> Optional.of(new CuentaAcceso(id,passwords.encode("Prueba-local-123"),"Usuario de prueba",role,school,true));
        var encoder = new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(keys.key())));
        var result = new LoginUseCase(repository,passwords,encoder,"practia",30).execute("usuario@practia.local","Prueba-local-123");
        var decoder = NimbusJwtDecoder.withPublicKey(keys.publicKey()).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("practia"));
        var token = decoder.decode((String) result.get("accessToken"));
        assertEquals(id.toString(),token.getSubject());
        assertEquals(List.of(role),token.getClaimAsStringList("roles"));
        assertEquals(school.toString(),token.getClaimAsString("escuela_id"));
        assertEquals(1800L,result.get("expiresIn"));
    }

    @Test void rechazaContrasenaIncorrectaSinEmitirToken() {
        assertRejected(true,"incorrecta");
    }

    @Test void rechazaCuentaInactivaSinEmitirToken() {
        assertRejected(false,"Prueba-local-123");
    }

    private void assertRejected(boolean active,String password) {
        CuentaAccesoRepository repository = email -> Optional.of(new CuentaAcceso(UUID.randomUUID(),passwords.encode("Prueba-local-123"),"Usuario de prueba","ESTUDIANTE",UUID.randomUUID(),active));
        JwtEncoder encoder = parameters -> {throw new AssertionError("No debe emitir token");};
        var usecase = new LoginUseCase(repository,passwords,encoder,"practia",30);
        var error = assertThrows(ResponseStatusException.class,()->usecase.execute("usuario@practia.local",password));
        assertEquals(401,error.getStatusCode().value());
    }

    @Test void eliminaEspaciosDelCorreoAntesDeConsultar() {
        CuentaAccesoRepository repository = email -> {assertEquals("usuario@practia.local",email);return Optional.empty();};
        JwtEncoder encoder = parameters -> {throw new AssertionError("No debe emitir token");};
        assertThrows(ResponseStatusException.class,()->new LoginUseCase(repository,passwords,encoder,"practia",30).execute(" usuario@practia.local ","cualquiera"));
    }

    @Test void rechazaTokenExpiradoAunqueLaFirmaSeaValida() throws Exception {
        var keys = new IdentityKeys(directory.toString());
        var encoder = new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(keys.key())));
        var now = Instant.now();
        var claims = JwtClaimsSet.builder().issuer("practia").subject(UUID.randomUUID().toString()).issuedAt(now.minusSeconds(7200)).expiresAt(now.minusSeconds(3600)).build();
        var header = JwsHeader.with(SignatureAlgorithm.RS256).keyId("practia-local-v1").build();
        var token = encoder.encode(JwtEncoderParameters.from(header,claims)).getTokenValue();
        var decoder = NimbusJwtDecoder.withPublicKey(keys.publicKey()).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("practia"));
        assertThrows(JwtValidationException.class,()->decoder.decode(token));
    }
}
