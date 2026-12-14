package cl.duoc.escuelamusica.model;

public class CursoPiano extends Curso {

    private static final double COSTO_BASE = 55000;

    private String tipoPiano;
    private boolean modalidadCompartida;

    public CursoPiano(String rut, String nombreAlumno, String profesor, String jornada, String nivelTeoria,
                      boolean contratoAnual, String tipoPiano, boolean modalidadCompartida) {
        super(rut, nombreAlumno, profesor, jornada, nivelTeoria, contratoAnual);
        setTipoPiano(tipoPiano);
        setModalidadCompartida(modalidadCompartida);
    }

    public String getTipoPiano() {
        return tipoPiano;
    }

    public void setTipoPiano(String tipoPiano) {
        if (tipoPiano == null || tipoPiano.isBlank()) {
            throw new IllegalArgumentException("El tipo de piano no puede estar vacío.");
        }
        this.tipoPiano = tipoPiano.trim();
    }

    public boolean isModalidadCompartida() {
        return modalidadCompartida;
    }

    public void setModalidadCompartida(boolean modalidadCompartida) {
        this.modalidadCompartida = modalidadCompartida;
    }

    @Override
    public double calcularCostoMensual() {
        return COSTO_BASE;
    }

    @Override
    public String getTipo() {
        return "Curso Piano";
    }
}