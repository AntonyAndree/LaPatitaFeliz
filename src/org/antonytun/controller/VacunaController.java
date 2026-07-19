package org.antonytun.controller;

import com.mysql.jdbc.PreparedStatement;
import java.net.URL;
import java.util.ArrayList;
import java.sql.ResultSet;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javax.swing.JOptionPane;
import org.antonytun.bean.Vacuna;
import org.antonytun.db.Conexion;
import org.antonytun.system.Principal;

public class VacunaController implements Initializable {
    private Principal escenarioPrincipal;
    private enum operaciones {GUARDAR, ELIMINAR, ACTUALIZAR, NINGUNO}
    private operaciones tipoDeOperacion = operaciones.NINGUNO;
    private ObservableList<Vacuna> listaVacuna;
    @FXML private TextField txtCodigoVacuna;
    @FXML private TextField txtNombreVacuna;
    @FXML private TextField txtDosis;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtFrecuenciaMeses;
    @FXML private Button btnNuevo;
    @FXML private Button btnEliminar;
    @FXML private Button btnEditar;
    @FXML private Button btnReporte;
    @FXML private ImageView imgNuevo;
    @FXML private ImageView imgEditar;
    @FXML private ImageView imgEliminar;
    @FXML private ImageView imgReporte;
    @FXML private TableColumn colCodigoVacuna;
    @FXML private TableColumn colNombreVacuna;
    @FXML private TableColumn colDosis;
    @FXML private TableColumn colFrecuenciaMeses;
    @FXML private TableColumn colDescripcion;
    @FXML private TableView tblVacunas;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        txtFrecuenciaMeses.setTextFormatter(new TextFormatter<String>(change -> {
            String limitarTelefono = change.getControlNewText();
            if (limitarTelefono.matches("\\d{0,8}")) {
                return change;
            } else {
                return null;
            }
        }));
        cargarDatos();
    }

    public void cargarDatos() {
        tblVacunas.setItems(getVacuna());
        colCodigoVacuna.setCellValueFactory(new PropertyValueFactory<Vacuna, Integer>("codigoVacuna"));
        colNombreVacuna.setCellValueFactory(new PropertyValueFactory<Vacuna, String>("nombreVacuna"));
        colDosis.setCellValueFactory(new PropertyValueFactory<Vacuna, String>("dosis"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<Vacuna, String>("descripcion"));
        colFrecuenciaMeses.setCellValueFactory(new PropertyValueFactory<Vacuna, Integer>("frecuenciaMeses"));
    }

    public void seleccionarElemento() {
        if (tblVacunas.getSelectionModel() != null && tblVacunas.getSelectionModel().getSelectedItem() != null) {
            Vacuna vacunaSeleccionada = (Vacuna) tblVacunas.getSelectionModel().getSelectedItem();
            txtCodigoVacuna.setText(String.valueOf(vacunaSeleccionada.getCodigoVacuna()));
            txtNombreVacuna.setText(vacunaSeleccionada.getNombreVacuna());
            txtDosis.setText(vacunaSeleccionada.getDosis());
            txtDescripcion.setText(vacunaSeleccionada.getDescripcion());
            txtFrecuenciaMeses.setText(String.valueOf(vacunaSeleccionada.getFrecuenciaMeses()));
        }
    }

    public void nuevo() {
        switch (tipoDeOperacion) {
            case NINGUNO:
                activarControles();
                limpiarControles();
                btnNuevo.setText("GUARDADR");
                btnEliminar.setText("CANCELARAR");
                btnEditar.setDisable(true);
                btnReporte.setDisable(true);
                imgNuevo.setImage(new Image("/org/antonytun/image/ImagenGuardar.png"));
                imgEliminar.setImage(new Image("/org/antonytun/image/ImagenCancelar.png"));
                tblVacunas.setDisable(true);
                tipoDeOperacion = operaciones.GUARDAR;
                break;
            case GUARDAR:
                guardar();
                limpiarControles();
                desactivarControles();
                btnNuevo.setText("AGREGAR");
                btnEliminar.setText("ELIMINAR");
                btnEditar.setDisable(false);
                btnReporte.setDisable(false);
                imgNuevo.setImage(new Image("/org/antonytun/image/ImagenAgregar.png"));
                imgEliminar.setImage(new Image("/org/antonytun/image/ImagenEliminar.png"));
                tblVacunas.setDisable(false);
                tipoDeOperacion = operaciones.NINGUNO;
                cargarDatos();
                break;
        }
    }

    public void guardar() {
        if (txtNombreVacuna.getText().isEmpty() ||
            txtDosis.getText().isEmpty() ||
            txtDescripcion.getText().isEmpty() ||
            txtFrecuenciaMeses.getText().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Ingrese La Información Completa", "Campos Vacios", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Vacuna registro = new Vacuna();
        registro.setNombreVacuna(txtNombreVacuna.getText());
        registro.setDosis(txtDosis.getText());
        registro.setDescripcion(txtDescripcion.getText());
        registro.setFrecuenciaMeses(Integer.parseInt(txtFrecuenciaMeses.getText()));
        try {
            PreparedStatement procedimiento = (PreparedStatement) Conexion.getInstance().getConexion().prepareCall("{call sp_AgregarVacuna(?, ?, ?, ?)}");
            procedimiento.setString(1, registro.getNombreVacuna());
            procedimiento.setString(2, registro.getDosis());
            procedimiento.setString(3, registro.getDescripcion());
            procedimiento.setInt(4, registro.getFrecuenciaMeses());
            procedimiento.execute();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void eliminar() {
        switch (tipoDeOperacion) {
            case GUARDAR:
                desactivarControles();
                limpiarControles();
                btnNuevo.setText("GUARDAR");
                btnEliminar.setText("CANCELAR");
                btnEditar.setDisable(false);
                btnReporte.setDisable(false);
                imgNuevo.setImage(new Image("/org/antonytun/image/ImagenGuardar.png"));
                imgEliminar.setImage(new Image("/org/antonytun/image/ImagenCancelar.png"));
                tipoDeOperacion = operaciones.NINGUNO;
                break;
            default:
                if (tblVacunas.getSelectionModel().getSelectedItem() != null) {
                    int respuesta = JOptionPane.showConfirmDialog(null, "¿Está seguro de eliminar el registro?", "Eliminar Vacuna", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                    if (respuesta == JOptionPane.YES_OPTION) {
                        try {
                            PreparedStatement procedimiento = (PreparedStatement) Conexion.getInstance().getConexion().prepareCall("{call sp_EliminarVacuna(?)}");
                            procedimiento.setInt(1, ((Vacuna) tblVacunas.getSelectionModel().getSelectedItem()).getCodigoVacuna());
                            procedimiento.execute();
                            listaVacuna.remove(tblVacunas.getSelectionModel().getSelectedIndex());
                            limpiarControles();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Debe Seleccionar un elemento");
                }
        }
    }

    public void editar() {
        switch (tipoDeOperacion) {
            case NINGUNO:
                if (tblVacunas.getSelectionModel().getSelectedItem() != null) {
                    btnNuevo.setDisable(true);
                    btnEliminar.setDisable(true);
                    btnEditar.setText("ACTUALIZAR");
                    btnReporte.setText("CANCELAR");
                    imgEditar.setImage(new Image("/org/antonytun/image/ImagenActualizar.png"));
                    imgReporte.setImage(new Image("/org/antonytun/image/ImagenCancelar.png"));
                    activarControles();
                    tipoDeOperacion = operaciones.ACTUALIZAR;
                } else {
                    JOptionPane.showMessageDialog(null, "Debe seleccionar un elemento!");
                }
                break;
            case ACTUALIZAR:
                actualizar();
                limpiarControles();
                desactivarControles();
                btnNuevo.setDisable(false);
                btnEliminar.setDisable(false);
                btnEditar.setText("     EDITAR");
                btnReporte.setText("     REPORTE");
                imgEditar.setImage(new Image("/org/antonytun/image/ImagenEditar.png"));
                imgReporte.setImage(new Image("/org/antonytun/image/ImagenReporte.png"));
                cargarDatos();
                tipoDeOperacion = operaciones.NINGUNO;
                break;
        }
    }

    public void actualizar() {
        try {
            PreparedStatement procedimiento = (PreparedStatement) Conexion.getInstance().getConexion().prepareCall("{call sp_EditarVacunas(?,?,?,?,?)}");
            Vacuna registro = (Vacuna) tblVacunas.getSelectionModel().getSelectedItem();
            registro.setNombreVacuna(txtNombreVacuna.getText());
            registro.setDosis(txtDosis.getText());
            registro.setDescripcion(txtDescripcion.getText());
            registro.setFrecuenciaMeses(Integer.parseInt(txtFrecuenciaMeses.getText()));
            procedimiento.setInt(1, registro.getCodigoVacuna());
            procedimiento.setString(2, registro.getNombreVacuna());
            procedimiento.setString(3, registro.getDosis());
            procedimiento.setString(4, registro.getDescripcion());
            procedimiento.setInt(5, registro.getFrecuenciaMeses());
            procedimiento.execute();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void generarReporte() {
        switch (tipoDeOperacion) {
            case NINGUNO:
                break;
            case ACTUALIZAR:
                desactivarControles();
                limpiarControles();
                btnNuevo.setDisable(false);
                btnEliminar.setDisable(false);
                btnEditar.setText("    EDITAR");
                btnReporte.setText("    REPORTE");
                imgEditar.setImage(new Image("/org/antonytun/image/ImagenEditar.png"));
                imgReporte.setImage(new Image("/org/antonytun/image/ImagenReporte.png"));
                tipoDeOperacion = operaciones.NINGUNO;
                break;
        }
    }

    public ObservableList<Vacuna> getVacuna() {
        ArrayList<Vacuna> lista = new ArrayList<Vacuna>();
        try {
            PreparedStatement procedimiento = (PreparedStatement) Conexion.getInstance().getConexion().prepareCall("{call sp_ListarVacunas}");
            ResultSet resultado = procedimiento.executeQuery();
            while (resultado.next()) {
                lista.add(new Vacuna(resultado.getInt("codigovacuna"),
                        resultado.getString("nombreVacuna"),
                        resultado.getString("dosis"),
                        resultado.getString("descripcion"),
                        resultado.getInt("frecuenciaMeses")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return listaVacuna = FXCollections.observableArrayList(lista);
    }

    public void desactivarControles() {
        txtCodigoVacuna.setEditable(false);
        txtNombreVacuna.setEditable(false);
        txtDosis.setEditable(false);
        txtDescripcion.setEditable(false);
        txtFrecuenciaMeses.setEditable(false);
    }

    public void activarControles() {
        txtCodigoVacuna.setEditable(false);
        txtNombreVacuna.setEditable(true);
        txtDosis.setEditable(true);
        txtDescripcion.setEditable(true);
        txtFrecuenciaMeses.setEditable(true);
    }

    public void limpiarControles() {
        txtCodigoVacuna.clear();
        txtNombreVacuna.clear();
        txtDosis.clear();
        txtDescripcion.clear();
        txtFrecuenciaMeses.clear();
    }

    public Principal getEscenarioPrincipal() {
        return escenarioPrincipal;
    }

    public void setEscenarioPrincipal(Principal escenarioPrincipal) {
        this.escenarioPrincipal = escenarioPrincipal;
    }

    public void menuPrincipal() {
        escenarioPrincipal.menuPrincipal();
    }
}
