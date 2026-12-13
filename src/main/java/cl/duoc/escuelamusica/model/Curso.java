package cl.duoc.escuelamusica.model;

public abstract class Curso implements Contratable {

    private static final int MESES_CONTRATO_ANUAL = 12;
    private static final double DESCUENTO_CONTRATO_ANUAL = 0.20;

    private int id;
    private String rut;
    private String nombreAlumno;
    private String profesor;
    private String jornada;
    private String nivelTeoria;
    private boolean contratoAnual;

    protected Curso() {
    }

    public Curso(String rut, String nombreAlumno, String profesor, String jornada, String nivelTeoria, boolean contratoAnual) {
        this.rut = rut;
        this.nombreAlumno = nombreAlumno;
        this.profesor = profesor;
        this.jornada = jornada;
        this.nivelTeoria = nivelTeoria;
        this.contratoAnual = contratoAnual;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombreAlumno() {
        return nombreAlumno;
    }

    public void setNombreAlumno(String nombreAlumno) {
        this.nombreAlumno = nombreAlumno;
    }

    public String getProfesor() {
        return profesor;
    }

    public void setProfesor(String profesor) {
        this.profesor = profesor;
    }

    public String getJornada() {
        return jornada;
    }

    public void setJornada(String jornada) {
        this.jornada = jornada;
    }

    public String getNivelTeoria() {
        return nivelTeoria;
    }

    public void setNivelTeoria(String nivelTeoria) {
        this.nivelTeoria = nivelTeoria;
    }

    @Override
    public boolean isContratoAnual() {
        return contratoAnual;
    }

    public void setContratoAnual(boolean contratoAnual) {
        this.contratoAnual = contratoAnual;
    }

    public String getModalidadContrato() {
        if (contratoAnual) {
            return "Anual (20% desc.)";
        }
        return "Mensual";
    }

    public abstract double calcularCostoMensual();

    public abstract String getTipo();

    @Override
    public double calcularAhorroAnual() {
        if (contratoAnual) {
            double valorAnualBase = calcularCostoMensual() * MESES_CONTRATO_ANUAL;
            return valorAnualBase * DESCUENTO_CONTRATO_ANUAL;
        }
        return 0;
    }

    public double calcularCostoTotal() {
        if (contratoAnual) {
            double valorAnualBase = calcularCostoMensual() * MESES_CONTRATO_ANUAL;
            return valorAnualBase - calcularAhorroAnual();
        }
        return calcularCostoMensual();
    }

    @Override
    public String toString() {
        return "RUT: " + rut + " | Alumno: " + nombreAlumno + " | Curso: " + getTipo();
    }
}