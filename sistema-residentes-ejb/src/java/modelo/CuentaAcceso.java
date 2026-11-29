package modelo;
import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.*;
@Entity
@Table(name="CuentaAcceso")
public class CuentaAcceso implements Serializable {
 private static final long serialVersionUID=1L;
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer idCuentaAcceso;
 @NotNull @OneToOne(optional=false) @JoinColumn(name="idUsuario",nullable=false,unique=true) private Usuario usuario;
 @NotNull @Column(nullable=false,length=255) private String hashClave;
 @Column(nullable=false) private boolean correoConfirmado = true;
 @Column(nullable=false) private long versionSesion;
 public boolean isCorreoConfirmado(){return correoConfirmado;}
 public void setCorreoConfirmado(boolean valor){correoConfirmado=valor;}
 public long getVersionSesion(){return versionSesion;}
 public void setVersionSesion(long valor){versionSesion=valor;}
 public Integer getIdCuentaAcceso(){return idCuentaAcceso;}
 public void setIdCuentaAcceso(Integer value){idCuentaAcceso=value;}
 public Usuario getUsuario(){return usuario;}
 public void setUsuario(Usuario value){usuario=value;}
 public String getHashClave(){return hashClave;}
 public void setHashClave(String value){hashClave=value;}
}
