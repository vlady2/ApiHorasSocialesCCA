package sv.CCA.Asistencia_API.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "envios_notificacion")
public class EnvNotificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "notificacion_id", nullable = false)
    private Notificacion notificacion;

    @Column(name = "canal", nullable = false)
    private String canal;

    @Column(name = "destino", nullable = false, length = 180)
    private String destino;

    @Column(name = "estado", nullable = false)
    private String estado;

    @Column(name = "proveedor_referencia", nullable = false, length = 150)
    private String proveedorRef;

    @Column(name = "respuesta_proveedor", nullable = false, length = 500)
    private String respuestaRef;

    @Column(name = "intentos", nullable = false)
    private int intentos;

    @Column(name = "enviado_en")
    private LocalDateTime enviadoEn;

    @Column(name = "creado_en")
    private LocalDateTime creadoEn;

    public EnvNotificacion() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Notificacion getNotificacion() { return notificacion; }
    public void setNotificacion(Notificacion notificacion) { this.notificacion = notificacion; }
    public String getCanal() { return canal; }
    public void setCanal(String canal) { this.canal =canal; }
    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getProveedorReferencia() { return proveedorRef; }
    public void setProveedorReferencia(String proveedorRef) { this.proveedorRef = proveedorRef; }
    public String getRespuestaProveedor() { return respuestaRef; }
    public void setRespuestoProveedor(String respuestaProveedor) { this.respuestaRef = respuestaProveedor; }
    public int getIntento() { return intentos; }
    public void setIntentos(int intentos) { this.intentos = intentos; }
    public LocalDateTime getEnviadoEn() { return enviadoEn; }
    public void setEnviadoEn(LocalDateTime enviadoEn) { this.enviadoEn = enviadoEn; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
}