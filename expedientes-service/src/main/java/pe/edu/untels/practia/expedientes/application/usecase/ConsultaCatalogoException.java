package pe.edu.untels.practia.expedientes.application.usecase;
public class ConsultaCatalogoException extends RuntimeException {
    public enum Tipo { SIN_ACCESO, CATALOGO_NO_DISPONIBLE, FORMATO_NO_DISPONIBLE, LECTURA_NO_DISPONIBLE }
    private final Tipo tipo;
    public ConsultaCatalogoException(Tipo tipo,String message) { super(message);this.tipo=tipo; }
    public Tipo tipo() { return tipo; }
}
