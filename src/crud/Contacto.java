package crud;

public class Contacto {
    static final String SEPARADOR = "!";
    private final int id;
    private final String nombre;
    private final String telefono;
    private final String correo;

    public Contacto(int id, String nombre, String telefono, String correo) {
        this.id = id;
        this.nombre = nombre;
        this.telefono = telefono;
        this.correo = correo;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public String aLinea() {
        return String.join(SEPARADOR, String.valueOf(id), nombre, telefono, correo);
    }

    public static Contacto desdeLinea(String linea) {
        String[] partes = linea.split(SEPARADOR, -1);
        if (partes.length != 4) {
            throw new IllegalArgumentException("Línea con formato inválido: " + linea);
        }
        return new Contacto(Integer.parseInt(partes[0].trim()), partes[1], partes[2], partes[3]);
    }

    public Object[] aFila() {
        return new Object[] {id, nombre, telefono, correo};
    }
}
