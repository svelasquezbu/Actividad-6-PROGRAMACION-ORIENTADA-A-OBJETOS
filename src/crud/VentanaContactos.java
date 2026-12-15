package crud;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.IOException;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class VentanaContactos extends JFrame {
    private static final String[] COLUMNAS = {"ID", "Nombre", "Teléfono", "Correo"};
    final JTextField campoId = new JTextField(20);
    final JTextField campoNombre = new JTextField(20);
    final JTextField campoTelefono = new JTextField(20);
    final JTextField campoCorreo = new JTextField(20);
    final JButton botonCrear = new JButton("Create");
    final JButton botonLeer = new JButton("Read");
    final JButton botonActualizar = new JButton("Update");
    final JButton botonEliminar = new JButton("Delete");
    final JButton botonLimpiar = new JButton("Limpiar");
    final JTable tabla;
    final JLabel etiquetaEstado = new JLabel(" ");
    private final DefaultTableModel modelo;
    private final ArchivoContactos archivo;
    private int fila;

    public VentanaContactos(ArchivoContactos archivo) {
        super("Agenda de contactos - CRUD con archivo de texto");
        this.archivo = archivo;
        modelo =
                new DefaultTableModel(COLUMNAS, 0) {
                    @Override
                    public boolean isCellEditable(int fila, int columna) {
                        return false;
                    }
                };
        tabla = new JTable(modelo);
        inicio();
        refrescarTabla();
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void inicio() {
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Datos del contacto"));
        agregarFila(formulario, "ID:", campoId);
        agregarFila(formulario, "Nombre:", campoNombre);
        agregarFila(formulario, "Teléfono:", campoTelefono);
        agregarFila(formulario, "Correo:", campoCorreo);
        JPanel botones = new JPanel(new GridLayout(5, 1, 0, 8));
        botones.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 4));
        for (JButton boton : new JButton[] {botonCrear, botonLeer, botonActualizar, botonEliminar, botonLimpiar}) {
            boton.setFont(boton.getFont().deriveFont(Font.BOLD));
            botones.add(boton);
        }
        botonCrear.addActionListener(evento -> ejecutar(this::crear));
        botonLeer.addActionListener(evento -> ejecutar(this::leer));
        botonActualizar.addActionListener(evento -> ejecutar(this::actualizar));
        botonEliminar.addActionListener(evento -> ejecutar(this::eliminar));
        botonLimpiar.addActionListener(evento -> limpiarCampos());
        tabla.setRowHeight(22);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getSelectionModel()
                .addListSelectionListener(
                        evento -> {
                            if (!evento.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) {
                                mostrarFila(tabla.getSelectedRow());
                            }
                        });
        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setPreferredSize(new Dimension(640, 180));
        desplazamiento.setBorder(BorderFactory.createTitledBorder("Contactos en " + archivo.getRuta().getFileName()));
        JPanel superior = new JPanel(new BorderLayout());
        superior.add(formulario, BorderLayout.CENTER);
        superior.add(botones, BorderLayout.EAST);
        JPanel estado = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        estado.add(etiquetaEstado);
        JPanel contenido = new JPanel(new BorderLayout(0, 10));
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 10, 6, 10));
        contenido.add(superior, BorderLayout.NORTH);
        contenido.add(desplazamiento, BorderLayout.CENTER);
        contenido.add(estado, BorderLayout.SOUTH);
        setContentPane(contenido);
    }

    private void agregarFila(JPanel panel, String texto, JComponent componente) {
        GridBagConstraints restricciones = new GridBagConstraints();
        restricciones.gridy = fila++;
        restricciones.insets = new Insets(5, 6, 5, 6);
        restricciones.anchor = GridBagConstraints.WEST;
        restricciones.gridx = 0;
        panel.add(new JLabel(texto), restricciones);
        restricciones.gridx = 1;
        restricciones.fill = GridBagConstraints.HORIZONTAL;
        restricciones.weightx = 1;
        panel.add(componente, restricciones);
    }

    private interface Accion {
        void ejecutar() throws IOException;
    }

    private void ejecutar(Accion accion) {
        try {
            accion.ejecutar();
        } catch (IllegalArgumentException error) {
            mostrarEstado(error.getMessage(), true);
            JOptionPane.showMessageDialog(this, error.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IOException error) {
            mostrarEstado("Error de archivo: " + error.getMessage(), true);
            JOptionPane.showMessageDialog(
                    this, "Error de archivo: " + error.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    int leerId() {
        String texto = campoId.getText().trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar el ID del contacto.");
        }
        try {
            int id = Integer.parseInt(texto);
            if (id <= 0) {
                throw new IllegalArgumentException("El ID debe ser un número entero positivo.");
            }
            return id;
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("El ID debe ser un número entero positivo.");
        }
    }

    Contacto leerContacto() {
        int id = leerId();
        String nombre = campoNombre.getText().trim();
        String telefono = campoTelefono.getText().trim();
        String correo = campoCorreo.getText().trim();
        if (nombre.isEmpty() || telefono.isEmpty() || correo.isEmpty()) {
            throw new IllegalArgumentException("Nombre, teléfono y correo son obligatorios.");
        }
        if (String.join("", nombre, telefono, correo).contains(Contacto.SEPARADOR)) {
            throw new IllegalArgumentException("Los datos no pueden contener el carácter " + Contacto.SEPARADOR);
        }
        if (!telefono.matches("[0-9 +()-]{7,15}")) {
            throw new IllegalArgumentException("El teléfono debe tener entre 7 y 15 dígitos.");
        }
        if (!correo.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("El correo no tiene un formato válido.");
        }
        return new Contacto(id, nombre, telefono, correo);
    }

    void crear() throws IOException {
        Contacto contacto = leerContacto();
        archivo.crear(contacto);
        refrescarTabla();
        mostrarEstado("Contacto " + contacto.getId() + " creado.", false);
        limpiarCampos();
    }

    void leer() throws IOException {
        if (campoId.getText().isBlank()) {
            refrescarTabla();
            mostrarEstado("Se leyeron " + modelo.getRowCount() + " contactos del archivo.", false);
            return;
        }
        int id = leerId();
        Optional<Contacto> encontrado = archivo.buscar(id);
        if (encontrado.isEmpty()) {
            throw new IllegalArgumentException("No existe un contacto con el ID " + id + ".");
        }
        Contacto contacto = encontrado.get();
        campoNombre.setText(contacto.getNombre());
        campoTelefono.setText(contacto.getTelefono());
        campoCorreo.setText(contacto.getCorreo());
        mostrarEstado("Contacto " + id + " leído del archivo.", false);
    }

    void actualizar() throws IOException {
        Contacto contacto = leerContacto();
        archivo.actualizar(contacto);
        refrescarTabla();
        mostrarEstado("Contacto " + contacto.getId() + " actualizado.", false);
    }

    void eliminar() throws IOException {
        int id = leerId();
        if (archivo.buscar(id).isEmpty()) {
            throw new IllegalArgumentException("No existe un contacto con el ID " + id + ".");
        }
        int respuesta =
                JOptionPane.showConfirmDialog(
                        this, "¿Eliminar el contacto con ID " + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (respuesta == JOptionPane.YES_OPTION) {
            eliminarSinConfirmar(id);
        }
    }

    void eliminarSinConfirmar(int id) throws IOException {
        archivo.eliminar(id);
        refrescarTabla();
        limpiarCampos();
        mostrarEstado("Contacto " + id + " eliminado.", false);
    }

    void refrescarTabla() {
        modelo.setRowCount(0);
        try {
            for (Contacto contacto : archivo.leerTodos()) {
                modelo.addRow(contacto.aFila());
            }
        } catch (IOException | IllegalArgumentException error) {
            mostrarEstado("No se pudo leer el archivo: " + error.getMessage(), true);
        }
    }

    private void mostrarFila(int indice) {
        campoId.setText(String.valueOf(modelo.getValueAt(indice, 0)));
        campoNombre.setText(String.valueOf(modelo.getValueAt(indice, 1)));
        campoTelefono.setText(String.valueOf(modelo.getValueAt(indice, 2)));
        campoCorreo.setText(String.valueOf(modelo.getValueAt(indice, 3)));
    }

    void mostrarEstado(String mensaje, boolean esError) {
        etiquetaEstado.setForeground(esError ? new Color(198, 40, 40) : new Color(46, 125, 50));
        etiquetaEstado.setText(mensaje);
    }

    void limpiarCampos() {
        campoId.setText("");
        campoNombre.setText("");
        campoTelefono.setText("");
        campoCorreo.setText("");
        tabla.clearSelection();
        campoId.requestFocusInWindow();
    }
}
