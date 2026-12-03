package sv.CCA.Asistencia_API.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(
    name = "notificaciones_envios",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_notificacion_canal",
            columnNames = {"notificacion_id", "canal"}
        )
    }
)
public class NotificacionEnvio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "notificacion_id", nullable = false)
    private Notificacion notificacion;

    @Column(name = "canal", nullable = false)
    private String canal;

    @Column(name = "destino", nullable = false)
    private String destino;

    @Column(name = "estado", nullable = false)
    private String estado = "PENDIENTE";

    @Column(name = "intentos", nullable = false)
    private Integer intentos = 0;

    @Column(name = "ultimo_error", columnDefinition = "TEXT")
    private String ultimoError;

    @Column(name = "enviada_en")
    private LocalDateTime enviadaEn;

    @Column(name = "ultimo_intento_en")
    private LocalDateTime ultimoIntentoEn;

    @Column(name = "creado_en", insertable = false, updatable = false)
    private LocalDateTime creadoEn;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Notificacion getNotificacion() {
        return notificacion;
    }

    public void setNotificacion(Notificacion notificacion) {
        this.notificacion = notificacion;
    }

    public String getCanal() {
        return canal;
    }

    public void setCanal(String canal) {
        this.canal = canal;
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        this.destino = destino;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Integer getIntentos() {
        return intentos;
    }

    public void setIntentos(Integer intentos) {
        this.intentos = intentos;
    }

    public String getUltimoError() {
        return ultimoError;
    }

    public void setUltimoError(String ultimoError) {
        this.ultimoError = ultimoError;
    }

    public LocalDateTime getEnviadaEn() {
        return enviadaEn;
    }

    public void setEnviadaEn(LocalDateTime enviadaEn) {
        this.enviadaEn = enviadaEn;
    }

    public LocalDateTime getUltimoIntentoEn() {
        return ultimoIntentoEn;
    }

    public void setUltimoIntentoEn(LocalDateTime ultimoIntentoEn) {
        this.ultimoIntentoEn = ultimoIntentoEn;
    }

    public LocalDateTime getCreadoEn() {
        return creadoEn;
    }
}