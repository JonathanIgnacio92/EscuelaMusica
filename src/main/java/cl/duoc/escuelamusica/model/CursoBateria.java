package cl.duoc.escuelamusica.model;

public class CursoBateria extends Curso {

    private static final double COSTO_BASE = 60000;

    private String tipoBateria;
    private boolean usoBaquetasPropias;

    public CursoBateria(String rut, String nombreAlumno, String profesor, String jornada, String nivelTeoria,
                        boolean contratoAnual, String tipoBateria, boolean usoBaquetasPropias) {
        super(rut, nombreAlumno, profesor, jornada, nivelTeoria, contratoAnual);
        setTipoBateria(tipoBateria);
        setUsoBaquetasPropias(usoBaquetasPropias);
    }

    public String getTipoBateria() {
        return tipoBateria;
    }

    public void setTipoBateria(String tipoBateria) {
        if (tipoBateria == null || tipoBateria.isBlank()) {
            throw new IllegalArgumentException("El tipo de batería no puede estar vacío.");
        }
        this.tipoBateria = tipoBateria.trim();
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