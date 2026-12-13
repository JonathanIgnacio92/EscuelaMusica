package cl.duoc.escuelamusica.model;

public class CursoBateria extends Curso {

    private static final double COSTO_BASE = 60000;

    private String tipoBateria;
    private boolean usoBaquetasPropias;

    public CursoBateria() {
    }

    public CursoBateria(String rut, String nombreAlumno, String profesor, String jornada, String nivelTeoria,
                        boolean contratoAnual, String tipoBateria, boolean usoBaquetasPropias) {
        super(rut, nombreAlumno, profesor, jornada, nivelTeoria, contratoAnual);
        this.tipoBateria = tipoBateria;
        this.usoBaquetasPropias = usoBaquetasPropias;
    }

    public String getTipoBateria() {
        return tipoBateria;
    }

    public void setTipoBateria(String tipoBateria) {
        this.tipoBateria = tipoBateria;
    }

    public boolean isUsoBaquetasPropias() {
        return usoBaquetasPropias;
    }

    public void setUsoBaquetasPropias(boolean usoBaquetasPropias) {
        this.usoBaquetasPropias = usoBaquetasPropias;
    }

    @Override
    public double calcularCostoMensual() {
        return COSTO_BASE;
    }

    @Override
    public String getTipo() {
        return "Curso Batería";
    }
}