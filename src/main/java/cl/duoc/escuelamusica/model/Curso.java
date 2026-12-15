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


    protected Curso(String rut, String nombreAlumno, String profesor, String jornada, String nivelTeoria, boolean contratoAnual) {
        setRut(rut);
        setNombreAlumno(nombreAlumno);
        setProfesor(profesor);
        setJornada(jornada);
        setNivelTeoria(nivelTeoria);
        setContratoAnual(contratoAnual);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT del alumno no puede estar vacío.");
        }
        this.rut = rut.trim();
    }

    public String getNombreAlumno() {
        return nombreAlumno;
    }

    public void setNombreAlumno(String nombreAlumno) {
        if (nombreAlumno == null || nombreAlumno.isBlank()) {
            throw new IllegalArgumentException("El nombre del alumno no puede estar vacío.");
        }
        this.nombreAlumno = nombreAlumno.trim();
    }

    public String getProfesor() {
        return profesor;
    }

    public void setProfesor(String profesor) {
        if (profesor == null || profesor.isBlank()) {
            throw new IllegalArgumentException("El profesor no puede estar vacío.");
        }
        this.profesor = profesor.trim();
    }

    public String getJornada() {
        return jornada;
    }

    public void setJornada(String jornada) {
        if (jornada == null || jornada.isBlank()) {
            throw new IllegalArgumentException("La jornada no puede estar vacía.");
        }
        this.jornada = jornada.trim();
    }

    public String getNivelTeoria() {
        return nivelTeoria;
    }

    public void setNivelTeoria(String nivelTeoria) {
        if (nivelTeoria == null || nivelTeoria.isBlank()) {
            throw new IllegalArgumentException("El nivel de teoría no puede estar vacío.");
        }
        this.nivelTeoria = nivelTeoria.trim();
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
    public double calcularCostoTotal(double porcentajeDescuentoExtra) {
        if (porcentajeDescuentoExtra < 0 || porcentajeDescuentoExtra > 1) {
            throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0 y 1.");
        }
        double total = calcularCostoTotal();
        return total - (total * porcentajeDescuentoExtra);
    }

    @Override
    public String toString() {
        return "RUT: " + rut + " | Alumno: " + nombreAlumno + " | Curso: " + getTipo();
    }
}