package co.sena.citas.datos;

import co.sena.citas.modelo.CitaMedica;
import co.sena.citas.modelo.Medico;
import java.util.List;

public interface RepositorioCitas {
    List<Medico> listarMedicos();
    List<CitaMedica> listarCitas();
    void guardar(CitaMedica cita);
    void cancelar(int id, int idPaciente);
}
