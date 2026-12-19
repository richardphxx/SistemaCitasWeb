package co.sena.citas.servicio;

import co.sena.citas.datos.RepositorioCitas;
import co.sena.citas.modelo.CitaMedica;
import co.sena.citas.modelo.Medico;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.Clock;
import java.util.Comparator;
import java.util.List;

public class ServicioCitas {
    private final RepositorioCitas repositorio;
    private final Clock reloj;
    private static final List<LocalTime> HORARIOS = List.of(
            LocalTime.of(8,0), LocalTime.of(9,0), LocalTime.of(10,0),
            LocalTime.of(14,0), LocalTime.of(15,0));

    public ServicioCitas(RepositorioCitas repositorio, Clock reloj) {
        this.repositorio = repositorio;
        this.reloj = reloj;
    }

    public List<Medico> listarMedicos() { return repositorio.listarMedicos(); }

    public synchronized List<CitaMedica> consultarCitas(int idPaciente) {
        return repositorio.listarCitas().stream()
                .filter(c -> c.getIdPaciente() == idPaciente)
                .sorted(Comparator.comparing(CitaMedica::getFecha)
                    .thenComparing(CitaMedica::getHora)).toList();
    }

    public synchronized CitaMedica buscarCita(int id, int idPaciente) {
        return consultarCitas(idPaciente).stream().filter(c -> c.getId() == id && c.isActiva())
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Cita activa no encontrada."));
    }

    public synchronized void guardar(int id, int idPaciente, int idMedico,
                                     LocalDate fecha, LocalTime hora, String motivo) {
        if (id != 0) buscarCita(id, idPaciente);
        if (fecha == null || hora == null || !HORARIOS.contains(hora)
                || !LocalDateTime.of(fecha,hora).isAfter(LocalDateTime.now(reloj))) {
            throw new IllegalArgumentException("Selecciona una fecha futura y un horario válido.");
        }
        Medico medico = listarMedicos().stream().filter(m -> m.getId() == idMedico)
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Selecciona un médico válido."));
        motivo = motivo == null ? "" : motivo.trim();
        if (motivo.length() > 255) throw new IllegalArgumentException("El motivo admite hasta 255 caracteres.");
        boolean ocupada = repositorio.listarCitas().stream().anyMatch(c -> c.isActiva()
                && c.getId() != id && c.getFecha().equals(fecha) && c.getHora().equals(hora)
                && (c.getMedico().getId() == idMedico || c.getIdPaciente() == idPaciente));
        if (ocupada) throw new IllegalArgumentException("Ya existe una cita en ese horario.");
        repositorio.guardar(new CitaMedica(id, idPaciente, medico, fecha, hora, motivo, "Confirmada"));
    }

    public synchronized void cancelar(int id, int idPaciente) {
        buscarCita(id, idPaciente);
        repositorio.cancelar(id, idPaciente);
    }
}
