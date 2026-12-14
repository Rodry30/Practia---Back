package pe.edu.untels.practia.identidad.infrastructure.persistence;
import jakarta.persistence.*;
import java.util.UUID;
@Entity @Table(name="usuario")
public class UsuarioEntity {
    @Id public UUID id;
    @Column(nullable=false, unique=true) public String email;
    @Column(name="password_hash", nullable=false) public String passwordHash;
    @Column(nullable=false) public String nombre;
    @Column(nullable=false) public String rol;
    @Column(name="escuela_id", nullable=false) public UUID escuelaId;
    @Column(nullable=false) public boolean activo;
    @Column(name="version_token",nullable=false) public long versionToken;
    @Column(name="cambiar_password",nullable=false) public boolean cambiarPassword;
    protected UsuarioEntity() {}
    public UsuarioEntity(UUID id, String email, String hash, String nombre, String rol, UUID escuela) {
        this.id=id; this.email=email; this.passwordHash=hash; this.nombre=nombre; this.rol=rol; this.escuelaId=escuela; this.activo=true;
    }
}
