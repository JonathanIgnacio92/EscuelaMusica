package cl.duoc.escuelamusica.repository;

import cl.duoc.escuelamusica.dao.CursoDAO;
import cl.duoc.escuelamusica.dao.CursoDAOMySQL;
import cl.duoc.escuelamusica.dao.PersistenciaException;
import cl.duoc.escuelamusica.model.Curso;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class CursoRepository {

    private final ObservableList<Curso> cursos = FXCollections.observableArrayList();
    private final CursoDAO dao = new CursoDAOMySQL();

    public ObservableList<Curso> obtenerTodos() {
        return FXCollections.unmodifiableObservableList(cursos);
    }

    public void cargar() throws PersistenciaException {
        cursos.setAll(dao.obtenerTodos());
    }

    public void agregar(Curso curso) throws PersistenciaException {
        validarRutUnico(curso.getRut(), -1);
        dao.insertar(curso);
        cursos.add(curso);
    }

    public void actualizar(Curso curso) throws PersistenciaException {
        validarRutUnico(curso.getRut(), curso.getId());
        dao.actualizar(curso);
        int indice = -1;
        for (int i = 0; i < cursos.size(); i++) {
            if (cursos.get(i).getId() == curso.getId()) {
                indice = i;
                break;
            }
        }
        if (indice >= 0) {
            cursos.set(indice, curso);
        }
    }

    public void eliminar(Curso curso) throws PersistenciaException {
        if (curso == null) {
            throw new IllegalArgumentException("La inscripción seleccionada no existe.");
        }
        dao.eliminar(curso.getId());
        cursos.remove(curso);
    }

    private void validarRutUnico(String rut, int idIgnorar) {
        for (Curso c : cursos) {
            if (c.getId() != idIgnorar && c.getRut().equalsIgnoreCase(rut)) {
                throw new IllegalArgumentException("El RUT " + rut + " ya se encuentra inscrito en un curso.");
            }
        }
    }
}