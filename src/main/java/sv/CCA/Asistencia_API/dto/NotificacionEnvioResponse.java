package sv.CCA.Asistencia_API.dto;

import java.time.LocalDateTime;

public class NotificacionEnvioResponse {

    private Long id;
    private String canal;
    private String destino;
    private String estado;
    private Integer intentos;
    private String ultimoError;
    private LocalDateTime enviadaEn;
    private LocalDateTime ultimoIntentoEn;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
}