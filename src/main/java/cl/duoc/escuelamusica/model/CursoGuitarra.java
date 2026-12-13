package cl.duoc.escuelamusica.model;

public class CursoGuitarra extends Curso {

    private static final double COSTO_BASE = 45000;

    private String tipoGuitarra;
    private boolean guitarraZurdo;

    public CursoGuitarra() {
    }

    public CursoGuitarra(String rut, String nombreAlumno, String profesor, String jornada, String nivelTeoria,
                         boolean contratoAnual, String tipoGuitarra, boolean guitarraZurdo) {
        super(rut, nombreAlumno, profesor, jornada, nivelTeoria, contratoAnual);
        this.tipoGuitarra = tipoGuitarra;
        this.guitarraZurdo = guitarraZurdo;
    }

    public String getTipoGuitarra() {
        return tipoGuitarra;
    }

    public void setTipoGuitarra(String tipoGuitarra) {
        this.tipoGuitarra = tipoGuitarra;
    }

    public boolean isGuitarraZurdo() {
        return guitarraZurdo;
    }

    public void setGuitarraZurdo(boolean guitarraZurdo) {
        this.guitarraZurdo = guitarraZurdo;
    }

    @Override
    public double calcularCostoMensual() {
        return COSTO_BASE;
    }

    @Override
    public String getTipo() {
        return "Curso Guitarra";
    }
}