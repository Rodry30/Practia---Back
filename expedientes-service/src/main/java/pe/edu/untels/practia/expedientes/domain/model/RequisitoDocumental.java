package pe.edu.untels.practia.expedientes.domain.model;
import java.util.UUID;
public record RequisitoDocumental(UUID id,String codigo,String nombre,String descripcion,int orden,String formatoReferencia,String formatoNombre) {}
