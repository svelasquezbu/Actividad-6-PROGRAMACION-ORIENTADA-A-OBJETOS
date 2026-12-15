package crud;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ArchivoContactos {
    private final Path ruta;

    public ArchivoContactos(Path ruta) {
        this.ruta = ruta;
    }

    public Path getRuta() {
        return ruta;
    }

    public List<Contacto> leerTodos() throws IOException {
        List<Contacto> contactos = new ArrayList<>();
        if (!Files.exists(ruta)) {
            return contactos;
        }
        try (BufferedReader lector = Files.newBufferedReader(ruta, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (!linea.isBlank()) {
                    contactos.add(Contacto.desdeLinea(linea));
                }
            }
        }
        return contactos;
    }

    public Optional<Contacto> buscar(int id) throws IOException {
        return leerTodos().stream().filter(contacto -> contacto.getId() == id).findFirst();
    }

    public void crear(Contacto contacto) throws IOException {
        if (buscar(contacto.getId()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un contacto con el ID " + contacto.getId() + ".");
        }
        List<Contacto> contactos = leerTodos();
        contactos.add(contacto);
        escribirTodos(contactos);
    }

    public void actualizar(Contacto contacto) throws IOException {
        List<Contacto> contactos = leerTodos();
        int posicion = posicionDe(contactos, contacto.getId());
        contactos.set(posicion, contacto);
        escribirTodos(contactos);
    }

    public void eliminar(int id) throws IOException {
        List<Contacto> contactos = leerTodos();
        contactos.remove(posicionDe(contactos, id));
        escribirTodos(contactos);
    }

    private int posicionDe(List<Contacto> contactos, int id) {
        for (int i = 0; i < contactos.size(); i++) {
            if (contactos.get(i).getId() == id) {
                return i;
            }
        }
        throw new IllegalArgumentException("No existe un contacto con el ID " + id + ".");
    }

    private void escribirTodos(List<Contacto> contactos) throws IOException {
        Path temporal = ruta.resolveSibling(ruta.getFileName() + ".tmp");
        try (BufferedWriter escritor = Files.newBufferedWriter(temporal, StandardCharsets.UTF_8)) {
            for (Contacto contacto : contactos) {
                escritor.write(contacto.aLinea());
                escritor.newLine();
            }
        }
        Files.move(temporal, ruta, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }
}
