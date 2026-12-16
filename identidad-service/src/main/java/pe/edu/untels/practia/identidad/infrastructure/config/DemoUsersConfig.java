package pe.edu.untels.practia.identidad.infrastructure.config;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import pe.edu.untels.practia.identidad.infrastructure.persistence.*;
@Configuration @ConditionalOnProperty(name="practia.demo.enabled",havingValue="true")
public class DemoUsersConfig {
    @Bean CommandLineRunner demoUsers(UsuarioJpaRepository users, PasswordEncoder encoder, @Value("${practia.demo.password}") String password, org.springframework.jdbc.core.JdbcTemplate jdbc,@Value("${practia.initial-users.enabled:false}") boolean cargaInicial) {
        return args -> {
            if(cargaInicial)return;
            if (password.length()<12) throw new IllegalStateException("DEMO_PASSWORD debe contener al menos 12 caracteres");
            var escuela=UUID.fromString("00000000-0000-0000-0000-000000000001");
            jdbc.update("INSERT INTO escuela_acceso(id,nombre) VALUES(?,?) ON CONFLICT(id) DO NOTHING",escuela,"Escuela del prototipo");
            for (String rol : new String[]{"ESTUDIANTE","SECRETARIA","COMISION","DOCENTE","ADMINISTRADOR"}) {
                String email=rol.toLowerCase(java.util.Locale.ROOT)+"@practia.local";
                boolean rolRegistrado=Boolean.TRUE.equals(jdbc.queryForObject("SELECT EXISTS(SELECT 1 FROM usuario WHERE rol=? AND (?='ADMINISTRADOR' OR escuela_id=?))",Boolean.class,rol,rol,escuela));
                if (!rolRegistrado && users.findByEmailIgnoreCase(email).isEmpty()) users.save(new UsuarioEntity(UUID.randomUUID(),email,encoder.encode(password),"Demo "+rol,rol,escuela));
            }
        };
    }
}
