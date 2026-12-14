package cl.duoc.escuelamusica.dao;

import cl.duoc.escuelamusica.conexion.ConexionBD;
import cl.duoc.escuelamusica.model.Curso;
import cl.duoc.escuelamusica.model.CursoBateria;
import cl.duoc.escuelamusica.model.CursoGuitarra;
import cl.duoc.escuelamusica.model.CursoPiano;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CursoDAOMySQL implements CursoDAO {

    @Override
    public List<Curso> obtenerTodos() throws PersistenciaException {
        String sql =    "SELECT c.id, c.id_tipo, c.rut,"+
                "c.nombre_alumno, c.profesor, "+
                "c.jornada, c.nivel_teoria, c.contrato_anual, " +
                "c.tipo_guitarra, c.guitarra_zurdo, c.tipo_piano,"+
                "c.modalidad_compartida, c.tipo_bateria, c.uso_baquetas_propias " +
                "FROM curso c " +
                "INNER JOIN tipo_curso t "+
                "ON c.id_tipo = t.id_tipo " +
                "ORDER BY c.id";

        List<Curso> cursos = new ArrayList<>();

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int tipo = rs.getInt("id_tipo");
                Curso curso;

                if (tipo == 1) {
                    curso = new CursoGuitarra(
                            rs.getString("rut"),
                            rs.getString("nombre_alumno"),
                            rs.getString("profesor"),
                            rs.getString("jornada"),
                            rs.getString("nivel_teoria"),
                            rs.getBoolean("contrato_anual"),
                            rs.getString("tipo_guitarra"),
                            rs.getBoolean("guitarra_zurdo")
                    );
                } else if (tipo == 2) {
                    curso = new CursoPiano(
                            rs.getString("rut"),
                            rs.getString("nombre_alumno"),
                            rs.getString("profesor"),
                            rs.getString("jornada"),
                            rs.getString("nivel_teoria"),
                            rs.getBoolean("contrato_anual"),
                            rs.getString("tipo_piano"),
                            rs.getBoolean("modalidad_compartida")
                    );
                } else if (tipo == 3) {
                    curso = new CursoBateria(
                            rs.getString("rut"),
                            rs.getString("nombre_alumno"),
                            rs.getString("profesor"),
                            rs.getString("jornada"),
                            rs.getString("nivel_teoria"),
                            rs.getBoolean("contrato_anual"),
                            rs.getString("tipo_bateria"),
                            rs.getBoolean("uso_baquetas_propias")
                    );
                } else {
                    throw new PersistenciaException("Tipo de curso desconocido: " + tipo);
                }

                curso.setId(rs.getInt("id"));
                cursos.add(curso);
            }
            return cursos;

        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No fue posible consultar las inscripciones: "
                    + e.getMessage(), e);
        }
    }

    private void cargarParametros(PreparedStatement ps, Curso c) throws SQLException {

        if (c instanceof CursoGuitarra) {
            CursoGuitarra guitarra = (CursoGuitarra) c;
            ps.setInt(1, 1);
            ps.setString(8, guitarra.getTipoGuitarra());
            ps.setBoolean(9, guitarra.isGuitarraZurdo());
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.BOOLEAN);
            ps.setNull(12, Types.VARCHAR);
            ps.setNull(13, Types.BOOLEAN);
        } else if (c instanceof CursoPiano) {
            CursoPiano piano = (CursoPiano) c;
            ps.setInt(1, 2);
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.BOOLEAN);
            ps.setString(10, piano.getTipoPiano());
            ps.setBoolean(11, piano.isModalidadCompartida());
            ps.setNull(12, Types.VARCHAR);
            ps.setNull(13, Types.BOOLEAN);
        } else if (c instanceof CursoBateria) {
            CursoBateria bateria = (CursoBateria) c;
            ps.setInt(1, 3);
            ps.setNull(8, Types.VARCHAR);
            ps.setNull(9, Types.BOOLEAN);
            ps.setNull(10, Types.VARCHAR);
            ps.setNull(11, Types.BOOLEAN);
            ps.setString(12, bateria.getTipoBateria());
            ps.setBoolean(13, bateria.isUsoBaquetasPropias());
        } else {
            throw new SQLException("Tipo de curso no soportado.");
        }
        ps.setString(2, c.getRut());
        ps.setString(3, c.getNombreAlumno());
        ps.setString(4, c.getProfesor());
        ps.setString(5, c.getJornada());
        ps.setString(6, c.getNivelTeoria());
        ps.setBoolean(7, c.isContratoAnual());
    }

    @Override
    public void insertar(Curso curso) throws PersistenciaException {
        String sql = "INSERT INTO curso " +
                "(id_tipo, rut, nombre_alumno, profesor, jornada, nivel_teoria, contrato_anual, " +
                "tipo_guitarra, guitarra_zurdo, tipo_piano, modalidad_compartida, tipo_bateria, uso_baquetas_propias) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            cargarParametros(ps, curso);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se insertó ningún registro.");
            }

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    curso.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible insertar la inscripción: "
                    + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Curso curso) throws PersistenciaException {
        if (curso.getId() <= 0) {
            throw new PersistenciaException("Identificador inválido para actualizar.");
        }
        String sql = "UPDATE curso SET " +
                "id_tipo=?, rut=?, nombre_alumno=?," +
                " profesor=?, jornada=?, nivel_teoria=?," +
                " contrato_anual=?, tipo_guitarra=?, guitarra_zurdo=?," +
                " tipo_piano=?, modalidad_compartida=?, tipo_bateria=?, uso_baquetas_propias=? " +
                "WHERE id=?";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            cargarParametros(ps, curso);
            ps.setInt(14, curso.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la inscripción a actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar la inscripción: "
                    + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        if (id <= 0) {
            throw new PersistenciaException("Identificador inválido para eliminar.");
        }
        String sql = "DELETE FROM curso WHERE id=?";

        try (Connection cn = ConexionBD.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la inscripción a eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la inscripción: "
                    + e.getMessage(), e);
        }
    }
}