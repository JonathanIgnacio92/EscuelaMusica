package cl.duoc.escuelamusica.dao;

import cl.duoc.escuelamusica.model.Curso;
import java.util.List;

public interface CursoDAO {

    List<Curso> obtenerTodos() throws PersistenciaException;

    void insertar(Curso curso) throws PersistenciaException;

    void actualizar(Curso curso) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}