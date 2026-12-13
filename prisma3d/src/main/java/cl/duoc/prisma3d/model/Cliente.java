package cl.duoc.prisma3d.model;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
/** Validar el rut y el telefono. Este no HEREDA*/
public class Cliente {

    private static final Pattern FORMATO_RUT = Pattern.compile("\\d{7,8}-[\\dK]");
    private static final Pattern FORMATO_TELEFONO = Pattern.compile("\\d{9}");
    public static final int NOMBRE_MAX = 80;

    private final String rut;
    private String nombre;
    private String telefono;
    private List<Encargo> encargos = new ArrayList<>();

    public Cliente(String rut, String nombre, String telefono) {
        this.rut = validarRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    private String validarRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT del cliente no puede estar vacío.");
        }
        String normalizado = rut.trim().toUpperCase();
        if (!FORMATO_RUT.matcher(normalizado).matches()) {
            throw new IllegalArgumentException(
                    "El RUT debe escribirse sin puntos y con guion, por ejemplo 12345678-5.");
        }
        return normalizado;
    }

    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
        }
        if (nombre.trim().length() > NOMBRE_MAX) {
            throw new IllegalArgumentException(
                    "El nombre del cliente puede tener como máximo " + NOMBRE_MAX + " caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("El teléfono del cliente no puede estar vacío.");
        }
        if (!FORMATO_TELEFONO.matcher(telefono.trim()).matches()) {
            throw new IllegalArgumentException(
                    "El teléfono debe tener exactamente 9 dígitos, por ejemplo 912345678.");
        }
        this.telefono = telefono.trim();
    }

    public List<Encargo> getEncargos() {
        return encargos;
    }

    public void agregarEncargo(Encargo encargo) {
        encargos.add(encargo);
    }

    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente)) return false;
        Cliente cliente = (Cliente) o;
        return rut.equals(cliente.rut);
    }

    @Override
    public int hashCode() {
        return rut.hashCode();
    }
}