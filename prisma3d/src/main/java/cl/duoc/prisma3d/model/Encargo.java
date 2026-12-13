package cl.duoc.prisma3d.model;

import java.util.List;

// Clase ABSTRACTA: lo común a todos
public abstract class Encargo {

    public static final int CANTIDAD_MIN = 1;
    public static final int CANTIDAD_MAX = 100; // CONSTANTE: el valor está en un solo lugar
    public static final int DESCRIPCION_MAX = 80;

    private final TipoEncargo tipo;
    private final String codigo;
    private String descripcion;
    private int cantidadPiezas;
    private EstadoEncargo estado;
    private Cliente cliente;

    protected Encargo(TipoEncargo tipo, String codigo, String descripcion,
                      int cantidadPiezas, EstadoEncargo estado, Cliente cliente) {
        this.tipo = tipo;
        this.codigo = validarCodigo(tipo, codigo);
        setDescripcion(descripcion);
        setCantidadPiezas(cantidadPiezas);
        setEstado(estado);
        setCliente(cliente);
    }

    public abstract int calcularValor(); //Metodo Abtracto: Sobreescribe y no se puede instanciar - tipo concreto

    public abstract String resumenDatosPropios();

    private String validarCodigo(TipoEncargo tipo, String codigo) { // Lanza IllegalArgumentException.
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código del encargo no puede estar vacío.");
        }
        String normalizado = codigo.trim().toUpperCase();
        if (!normalizado.matches(tipo.getPrefijoCodigo() + "-\\d{4}")) {
            throw new IllegalArgumentException("El código de un encargo de tipo " + tipo.getEtiqueta()
                    + " debe tener el formato " + tipo.getFormatoCodigo()
                    + " (por ejemplo, " + tipo.getPrefijoCodigo() + "-0001).");
        }
        return normalizado;
    }

    protected void validarRango(String campo, int valor, int minimo, int maximo) {
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException(
                    campo + " debe estar entre " + minimo + " y " + maximo + ".");
        }
    }

    protected String validarOpcion(String campo, String valor, List<String> permitidas) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("Debe elegir " + campo + ".");
        }
        if (!permitidas.contains(valor)) {
            throw new IllegalArgumentException("El valor " + valor + " no es válido para " + campo
                    + ". Opciones: " + permitidas + ".");
        }
        return valor;
    }

    public TipoEncargo getTipo() {
        return tipo;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción del encargo no puede estar vacía.");
        }
        if (descripcion.trim().length() > DESCRIPCION_MAX) {
            throw new IllegalArgumentException(
                    "La descripción puede tener como máximo " + DESCRIPCION_MAX + " caracteres.");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidadPiezas() {
        return cantidadPiezas;
    }

    public void setCantidadPiezas(int cantidadPiezas) {
        validarRango("La cantidad de piezas", cantidadPiezas, CANTIDAD_MIN, CANTIDAD_MAX);
        this.cantidadPiezas = cantidadPiezas;
    }

    public EstadoEncargo getEstado() {
        return estado;
    }

    public void setEstado(EstadoEncargo estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Debe elegir el estado del encargo.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El encargo debe estar asociado a un cliente.");
        }
        this.cliente = cliente;
    }

    @Override
    public String toString() {
        return codigo + " - " + descripcion + " (" + tipo.getEtiqueta() + ", " + estado.getEtiqueta() + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Encargo)) return false;
        Encargo encargo = (Encargo) o;
        return codigo.equals(encargo.codigo);
    }

    @Override
    public int hashCode() {
        return codigo.hashCode();
    }
}