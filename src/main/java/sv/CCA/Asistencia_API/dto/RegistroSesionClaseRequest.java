package sv.CCA.Asistencia_API.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

public class RegistroSesionClaseRequest {

    @NotNull(message = "El horario es obligatorio")
    private Long horarioId;

    @NotNull(message = "La fecha es obligatoria")
    private LocalDate fecha;

    public Long getHorarioId() {
        return horarioId;
    }

    public void setHorarioId(Long horarioId) {
        this.horarioId = horarioId;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }
}