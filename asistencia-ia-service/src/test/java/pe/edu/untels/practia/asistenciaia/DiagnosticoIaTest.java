package pe.edu.untels.practia.asistenciaia;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClientResponseException;
import pe.edu.untels.practia.asistenciaia.infrastructure.client.DiagnosticoIa;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
class DiagnosticoIaTest {
    @Test void distingueFacturacionCuotaYCredencialesSinExponerRespuesta() {
        for(int status:new int[]{400,401,402,403,404,429,503}) {
            var e=new RestClientResponseException("URL y clave PRIVADA",status,"error",null,"INFORME PRIVADO".getBytes(StandardCharsets.UTF_8),StandardCharsets.UTF_8);
            var d=DiagnosticoIa.de(e);
            assertEquals(status,d.http());assertFalse(d.mensaje().contains("PRIVAD"));
            if(status==402){assertEquals("CREDITOS_AGOTADOS",d.codigo());assertTrue(d.mensaje().contains("HTTP 402"));}
            if(status==429)assertEquals("CUOTA_AGOTADA",d.codigo());
        }
        assertEquals("ERROR_ANALISIS",DiagnosticoIa.de(new RuntimeException("secreto")).codigo());
        assertFalse(DiagnosticoIa.de(new RuntimeException("secreto")).mensaje().contains("secreto"));
    }
}
