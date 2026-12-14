package pe.edu.untels.practia.expedientes.application.usecase;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import pe.edu.untels.practia.expedientes.application.dto.AdjuntoSolicitud;
import pe.edu.untels.practia.expedientes.application.dto.ContextoEstudiante;
import pe.edu.untels.practia.expedientes.application.port.ArchivoConstanciaPort;
import pe.edu.untels.practia.expedientes.domain.model.ConstanciaEmitida;
import pe.edu.untels.practia.expedientes.domain.repository.ConstanciaRepository;
import pe.edu.untels.practia.expedientes.domain.repository.SolicitudRepository;

@Service
public class ConsultarConstanciaEstudianteUseCase {
    private final SolicitudRepository solicitudes;
    private final ConstanciaRepository constancias;
    private final ArchivoConstanciaPort archivos;

    public ConsultarConstanciaEstudianteUseCase(SolicitudRepository solicitudes,
            ConstanciaRepository constancias, ArchivoConstanciaPort archivos) {
        this.solicitudes=solicitudes; this.constancias=constancias; this.archivos=archivos;
    }

    public record ConstanciaDto(UUID id, UUID expedienteId, String numero, String nombre,
            long tamanio, Instant emitidaEn) {
        static ConstanciaDto desde(ConstanciaEmitida c) {
            return new ConstanciaDto(c.id(),c.expedienteId(),c.numero(),c.nombre(),c.tamanio(),c.emitidaEn());
        }
    }
    public record Pagina(List<ConstanciaDto> constancias,int pagina,int tamanio,boolean hayMas) {}
    public record Archivo(String nombre,byte[] contenido) {}

    private SolicitudException ausente() {
        return new SolicitudException(404,"CONSTANCIA_NO_DISPONIBLE",
                "La constancia no está disponible para tu cuenta o todavía no fue emitida.");
    }
    private ConstanciaEmitida propia(ContextoEstudiante c,UUID expedienteId) {
        var solicitud=solicitudes.propia(expedienteId,c.usuarioId(),c.escuelaId()).orElseThrow(this::ausente);
        if (!"CONSTANCIA_EMITIDA".equals(solicitud.estado())) throw ausente();
        return constancias.buscar(expedienteId,c.escuelaId())
                .filter(x->x.estudianteId().equals(c.usuarioId())).orElseThrow(this::ausente);
    }
    public ConstanciaDto consultar(ContextoEstudiante c,UUID expedienteId) {
        return ConstanciaDto.desde(propia(c,expedienteId));
    }
    public Pagina listar(ContextoEstudiante c,int pagina,int tamanio) {
        if (pagina<0||pagina>10000||tamanio<1||tamanio>50)
            throw new SolicitudException(400,"PAGINA_INVALIDA","Revisa la página solicitada.");
        var lista=constancias.listarPropias(c.usuarioId(),c.escuelaId(),tamanio+1,pagina*tamanio);
        return new Pagina(lista.stream().limit(tamanio).map(ConstanciaDto::desde).toList(),pagina,tamanio,lista.size()>tamanio);
    }
    public Archivo descargar(ContextoEstudiante c,UUID expedienteId) {
        var constancia=propia(c,expedienteId);
        var pdf=archivos.leer(constancia.ruta());
        if (pdf.length!=constancia.tamanio()||!AdjuntoSolicitud.hash(pdf).equals(constancia.sha256()))
            throw new SolicitudException(503,"ARCHIVO_NO_DISPONIBLE","No pudimos verificar el PDF de tu constancia.");
        return new Archivo(constancia.nombre(),pdf);
    }
}
