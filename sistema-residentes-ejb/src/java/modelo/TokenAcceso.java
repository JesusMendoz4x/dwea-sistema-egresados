package modelo;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Entity
@Table(name = "TokenAcceso", uniqueConstraints = @UniqueConstraint(columnNames = {"idCuentaAcceso", "tipo"}))
public class TokenAcceso implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long idTokenAcceso;
    @ManyToOne(optional = false) @JoinColumn(name = "idCuentaAcceso", nullable = false) private CuentaAcceso cuenta;
    @Column(nullable = false, length = 24) private String tipo;
    @Column(nullable = false, length = 255) private String correoDestino;
    @Column(nullable = false) private long versionCuenta;
    @Column(nullable = false, length = 64) private String hashCodigo;
    @Column(nullable = false, length = 32) private String sal;
    @Temporal(TemporalType.TIMESTAMP) @Column(nullable = false) private Date creado;
    @Temporal(TemporalType.TIMESTAMP) @Column(nullable = false) private Date vence;
    @Temporal(TemporalType.TIMESTAMP) @Column(nullable = false) private Date ventanaInicio;
    @Column(nullable = false) private int envios;
    @Column(nullable = false) private int intentos;
    @Column(nullable = false) private boolean usado;
    public TokenAcceso() { }
    public Long getIdTokenAcceso() { return idTokenAcceso; }
    public void setIdTokenAcceso(Long v) { idTokenAcceso = v; }
    public CuentaAcceso getCuenta() { return cuenta; }
    public void setCuenta(CuentaAcceso v) { cuenta = v; }
    public String getTipo() { return tipo; }
    public void setTipo(String v) { tipo = v; }
    public String getCorreoDestino() { return correoDestino; }
    public void setCorreoDestino(String v) { correoDestino = v; }
    public long getVersionCuenta() { return versionCuenta; }
    public void setVersionCuenta(long v) { versionCuenta = v; }
    public String getHashCodigo() { return hashCodigo; }
    public void setHashCodigo(String v) { hashCodigo = v; }
    public String getSal() { return sal; }
    public void setSal(String v) { sal = v; }
    public Date getCreado() { return creado; }
    public void setCreado(Date v) { creado = v; }
    public Date getVence() { return vence; }
    public void setVence(Date v) { vence = v; }
    public Date getVentanaInicio() { return ventanaInicio; }
    public void setVentanaInicio(Date v) { ventanaInicio = v; }
    public int getEnvios() { return envios; }
    public void setEnvios(int v) { envios = v; }
    public int getIntentos() { return intentos; }
    public void setIntentos(int v) { intentos = v; }
    public boolean isUsado() { return usado; }
    public void setUsado(boolean v) { usado = v; }
}
