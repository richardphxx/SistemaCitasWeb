package co.sena.citas.datos;

import co.sena.citas.modelo.CitaMedica;
import co.sena.citas.modelo.Medico;
import java.util.ArrayList;
import java.util.List;

public class RepositorioMemoria implements RepositorioCitas {
    private final List<Medico> medicos = List.of(
        new Medico(1, "Dra. Ana Pérez", "Medicina general"),
        new Medico(2, "Dr. Carlos Díaz", "Medicina general"),
        new Medico(3, "Dra. Laura Gómez", "Odontología"),
        new Medico(4, "Dr. Andrés Ruiz", "Pediatría"));
    private final List<CitaMedica> citas = new ArrayList<>();
    private int siguienteId = 1;

    public List<Medico> listarMedicos() { return medicos; }
    public List<CitaMedica> listarCitas() { return List.copyOf(citas); }

    public void guardar(CitaMedica cita) {
        if (cita.getId() == 0) {
            citas.add(cita.conId(siguienteId++));
            return;
        }
        for (int i = 0; i < citas.size(); i++) {
            CitaMedica anterior = citas.get(i);
            if (anterior.getId() == cita.getId()
                    && anterior.getIdPaciente() == cita.getIdPaciente()) {
                citas.set(i, cita);
                return;
            }
        }
        throw new IllegalArgumentException("La cita no existe.");
    }

    public void cancelar(int id, int idPaciente) {
        CitaMedica cita = citas.stream().filter(c -> c.getId() == id
                && c.getIdPaciente() == idPaciente).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("La cita no existe."));
        guardar(cita.cancelada());
    }
}
