package co.sena.citas.datos;

import co.sena.citas.modelo.CitaMedica;
import co.sena.citas.modelo.Medico;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RepositorioMySql implements RepositorioCitas {
    private final String url;
    private final String usuario;
    private final String clave;

    public RepositorioMySql(String url, String usuario, String clave) {
        this.url = url;
        this.usuario = usuario;
        this.clave = clave;
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }

    public List<Medico> listarMedicos() {
        String sql = "SELECT m.id_medico, CONCAT(m.nombre, ' ', m.apellido) AS nombre_medico, "
                + "e.nombre AS especialidad FROM medico m JOIN especialidad e "
                + "ON e.id_especialidad = m.id_especialidad ORDER BY e.nombre, m.nombre";
        List<Medico> medicos = new ArrayList<>();
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) medicos.add(new Medico(rs.getInt("id_medico"),
                    rs.getString("nombre_medico"), rs.getString("especialidad")));
        } catch (SQLException e) { throw new IllegalStateException("No se pudo consultar médicos.", e); }
        return medicos;
    }

    public List<CitaMedica> listarCitas() {
        String sql = "SELECT c.id_cita, c.id_paciente, c.fecha, c.hora, c.estado, c.motivo, "
                + "m.id_medico, CONCAT(m.nombre, ' ', m.apellido) AS nombre_medico, e.nombre AS especialidad "
                + "FROM cita c JOIN medico m ON c.id_medico = m.id_medico "
                + "JOIN especialidad e ON m.id_especialidad = e.id_especialidad";
        List<CitaMedica> citas = new ArrayList<>();
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Medico medico = new Medico(rs.getInt("id_medico"), rs.getString("nombre_medico"),
                        rs.getString("especialidad"));
                citas.add(new CitaMedica(rs.getInt("id_cita"), rs.getInt("id_paciente"), medico,
                        rs.getDate("fecha").toLocalDate(), rs.getTime("hora").toLocalTime(),
                        rs.getString("motivo"), rs.getString("estado")));
            }
        } catch (SQLException e) { throw new IllegalStateException("No se pudo consultar citas.", e); }
        return citas;
    }

    public void guardar(CitaMedica cita) {
        boolean nueva = cita.getId() == 0;
        String sql = nueva
                ? "INSERT INTO cita (id_medico, fecha, hora, estado, motivo, id_paciente) VALUES (?, ?, ?, ?, ?, ?)"
                : "UPDATE cita SET id_medico=?, fecha=?, hora=?, estado=?, motivo=? WHERE id_paciente=? AND id_cita=?";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cita.getMedico().getId());
            ps.setDate(2, Date.valueOf(cita.getFecha()));
            ps.setTime(3, Time.valueOf(cita.getHora()));
            ps.setString(4, cita.getEstado());
            ps.setString(5, cita.getMotivo());
            ps.setInt(6, cita.getIdPaciente());
            if (!nueva) ps.setInt(7, cita.getId());
            if (ps.executeUpdate() == 0) throw new IllegalArgumentException("La cita no existe.");
        } catch (SQLException e) { throw new IllegalStateException("No se pudo guardar la cita.", e); }
    }

    public void cancelar(int id, int idPaciente) {
        String sql = "UPDATE cita SET estado='Cancelada' WHERE id_cita=? AND id_paciente=?";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, idPaciente);
            if (ps.executeUpdate() == 0) throw new IllegalArgumentException("La cita no existe.");
        } catch (SQLException e) { throw new IllegalStateException("No se pudo cancelar la cita.", e); }
    }
}
