package co.sena.citas.modelo;

import java.time.LocalDate;
import java.time.LocalTime;

public class CitaMedica {
    private final int id;
    private final int idPaciente;
    private final Medico medico;
    private final LocalDate fecha;
    private final LocalTime hora;
    private final String motivo;
    private final String estado;

    public CitaMedica(int id, int idPaciente, Medico medico, LocalDate fecha,
                     LocalTime hora, String motivo, String estado) {
        this.id = id;
        this.idPaciente = idPaciente;
        this.medico = medico;
        this.fecha = fecha;
        this.hora = hora;
        this.motivo = motivo;
        this.estado = estado;
    }

    public int getId() { return id; }
    public int getIdPaciente() { return idPaciente; }
    public Medico getMedico() { return medico; }
    public LocalDate getFecha() { return fecha; }
    public LocalTime getHora() { return hora; }
    public String getMotivo() { return motivo; }
    public String getEstado() { return estado; }
    public boolean isActiva() { return !"Cancelada".equalsIgnoreCase(estado); }

    public CitaMedica conId(int nuevoId) {
        return new CitaMedica(nuevoId, idPaciente, medico, fecha, hora, motivo, estado);
    }

    public CitaMedica cancelada() {
        return new CitaMedica(id, idPaciente, medico, fecha, hora, motivo, "Cancelada");
    }
}
