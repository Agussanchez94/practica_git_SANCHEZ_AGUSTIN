package com.mycompany.nuevafarmacia;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import java.time.LocalDate;
import javafx.scene.control.DatePicker;

public class nuevafarmaciaController {

    private static final long SerialVersionUID = 1L;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtDosis;
    @FXML
    private DatePicker dpFecha;
    @FXML
    private ComboBox cbxTipo;
    @FXML
    private ComboBox<EObjetivo> cbxObjetivo;
    @FXML
    private ComboBox cbxReceta;
    @FXML
    private ListView<Producto> lista;
    @FXML
    private Label lblMensaje;

    ArrayList<Producto> producto = new ArrayList<>();
    private int posEditando = -1;   // -1 = no se está editando nada

    @FXML
    private void initialize() {
        //dpFecha.setEditable(false);     // solo se elige desde el calendario, no se puede escribir
        cbxObjetivo.getItems().addAll(EObjetivo.values());
        cbxReceta.getItems().add("Si");
        cbxReceta.getItems().add("No");
        cbxTipo.getItems().add("Medicamento");
        cbxTipo.getItems().add("Suplemento");
        leer();
        cbxObjetivo.setDisable(true);
        cbxReceta.setDisable(true);
    }

    @FXML
    private void agregar() {
        try {
            Producto nuevo = crearProducto();
            producto.add(nuevo);
            lista.getItems().setAll(producto);
            guardar();
            limpiarpantalla();
            posEditando = -1;
            lblMensaje.setText("Producto agregado");
        } catch (ErrorException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void modificar() {
        try {
            Producto p = lista.getSelectionModel().getSelectedItem();

            if (p == null) {
                throw new ErrorException("Seleccione un producto para modificar");
            }

            posEditando = lista.getSelectionModel().getSelectedIndex();

            txtNombre.setText(p.getNombre());
            txtDosis.setText(p.getDosis());
            dpFecha.setValue(LocalDate.parse(p.getFecha()));

            if (p instanceof Medicamento) {
                cbxTipo.setValue("Medicamento");     // dispara tipo(): habilita receta
                if (((Medicamento) p).isReceta()) {
                    cbxReceta.setValue("Si");
                } else {
                    cbxReceta.setValue("No");
                }
            } else {
                cbxTipo.setValue("Suplemento");      // dispara tipo(): habilita objetivo
                cbxObjetivo.setValue(((Suplementos) p).getObjetivo());
            }

            lblMensaje.setText("Edite los datos y presione Guardar cambios");

        } catch (ErrorException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void guardarCambios() {
        try {
            if (posEditando == -1) {
                throw new ErrorException("Primero seleccione un producto y presione Modificar");
            }

            Producto nuevo = crearProducto();
            producto.set(posEditando, nuevo);     // reemplaza, no agrega
            lista.getItems().setAll(producto);
            guardar();
            limpiarpantalla();
            posEditando = -1;                     // ya no se está editando nada
            lblMensaje.setText("Producto modificado");

        } catch (ErrorException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        try {
            Producto seleccionado = lista.getSelectionModel().getSelectedItem();

            if (seleccionado == null) {
                throw new ErrorException("Seleccione un producto para eliminar");
            }

            producto.remove(seleccionado);        // se saca del ArrayList
            lista.getItems().setAll(producto);    // se vuelve a mostrar
            guardar();                            // se guarda la lista completa
            posEditando = -1;
            lblMensaje.setText("Producto eliminado");

        } catch (ErrorException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void tipo() {
        if (cbxTipo.getValue() == null) {
            return;
        } else {
            if (cbxTipo.getSelectionModel().getSelectedItem().equals("Suplemento")) {
                cbxReceta.setDisable(true);
                cbxObjetivo.setDisable(false);
            }
            if (cbxTipo.getSelectionModel().getSelectedItem().equals("Medicamento")) {
                cbxObjetivo.setDisable(true);
                cbxReceta.setDisable(false);
            }
        }
    }

    // Valida el formulario y devuelve el producto armado (no toca la lista ni el archivo)
    private Producto crearProducto() throws ErrorException {
        if (txtNombre.getText().isEmpty()) {
            throw new ErrorException("Por favor ingrese el nombre");
        }
        if (txtDosis.getText().isEmpty()) {
            throw new ErrorException("Por favor ingrese una dosis");
        }
        if (dpFecha.getValue() == null) {
            throw new ErrorException("Seleccione la fecha de vencimiento");
        }
        String fecha = dpFecha.getValue().toString();   // queda como 2026-10-07
        if (cbxTipo.getValue() == null) {
            throw new ErrorException("Seleccione el tipo");
        }

        if (cbxTipo.getValue().equals("Medicamento")) {
            if (cbxReceta.getValue() == null) {
                throw new ErrorException("Indique si requiere receta");
            }
            boolean receta = cbxReceta.getValue().equals("Si");
            return new Medicamento(txtNombre.getText(), txtDosis.getText(), fecha, receta);
        } else {
            if (cbxObjetivo.getValue() == null) {
                throw new ErrorException("Seleccione el objetivo");
            }
            return new Suplementos(txtNombre.getText(), txtDosis.getText(), fecha, cbxObjetivo.getValue());
        }
    }

    private void limpiarpantalla() {
        txtNombre.clear();
        txtDosis.clear();
        dpFecha.setValue(null);
        cbxTipo.setValue(null);
        cbxReceta.setValue(null);
        cbxObjetivo.setValue(null);
        cbxReceta.setDisable(true);
        cbxObjetivo.setDisable(true);
    }

    private void guardar() {
        try {
            ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("farmacia.dat"));
            out.writeObject(producto);
            out.close();
        } catch (IOException e) {
            lblMensaje.setText("Error al guardar los datos");
        }
    }

    private void leer() {
        File archivo = new File("farmacia.dat");    // representa el archivo
        if (archivo.exists()) {                     // solo leo si el archivo existe
            ObjectInputStream ois = null;           // afuera del try para poder cerrarlo en el finally

            try {
                FileInputStream fis = new FileInputStream("farmacia.dat");
                ois = new ObjectInputStream(fis);
                producto = (ArrayList<Producto>) ois.readObject();

                lista.getItems().setAll(producto);
            } catch (FileNotFoundException e) {
                lblMensaje.setText("No se encontró el archivo");
            } catch (IOException | ClassNotFoundException e) {
                lblMensaje.setText("Error al leer el archivo");
            } finally {
                try {
                    if (ois != null) {
                        ois.close();
                    }
                } catch (IOException e) {
                    lblMensaje.setText("Error al cerrar el archivo");
                }
            }
        }
    }
}
