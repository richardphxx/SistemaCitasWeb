package co.sena.citas.servicio;

import co.sena.citas.datos.RepositorioMemoria;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ServicioCitasTest {
    private final ServicioCitas servicio = new ServicioCitas(new RepositorioMemoria(),
        Clock.fixed(Instant.parse("2026-12-18T15:00:00Z"), ZoneId.of("America/Bogota")));
    private final LocalDate fecha = LocalDate.of(2026,12,23);

    @Test void agendaConsultaReprogramaYCancela() {
        servicio.guardar(0, 1, 1, fecha, LocalTime.of(9,0), "Control");
        int id = servicio.consultarCitas(1).get(0).getId();
        servicio.guardar(id, 1, 2, fecha, LocalTime.of(10,0), "Control");
        assertEquals(LocalTime.of(10,0), servicio.buscarCita(id,1).getHora());
        servicio.cancelar(id,1);
        assertEquals("Cancelada", servicio.consultarCitas(1).get(0).getEstado());
        assertThrows(IllegalArgumentException.class, () -> servicio.buscarCita(id,1));
    }

    @Test void rechazaHorarioOcupado() {
        servicio.guardar(0,1,1,fecha,LocalTime.of(9,0),"");
        assertThrows(IllegalArgumentException.class, () ->
            servicio.guardar(0,2,1,fecha,LocalTime.of(9,0),""));
        assertThrows(IllegalArgumentException.class, () ->
            servicio.guardar(0,1,2,fecha,LocalTime.of(9,0),""));
    }

    @Test void rechazaFechaPasadaYMedicoInexistente() {
        assertThrows(IllegalArgumentException.class, () ->
            servicio.guardar(0,1,1,fecha.minusDays(10),LocalTime.of(9,0),""));
        assertThrows(IllegalArgumentException.class, () ->
            servicio.guardar(0,1,99,fecha,LocalTime.of(9,0),""));
    }

    @Test void impideModificarCitaDeOtroPaciente() {
        servicio.guardar(0,1,1,fecha,LocalTime.of(9,0),"");
        int id = servicio.consultarCitas(1).get(0).getId();
        assertTrue(servicio.consultarCitas(2).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> servicio.cancelar(id,2));
    }
}
