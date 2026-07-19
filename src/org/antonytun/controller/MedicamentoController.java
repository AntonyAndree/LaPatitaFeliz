package org.antonytun.controller;

import com.mysql.jdbc.PreparedStatement;
import eu.schudt.javafx.controls.calendar.DatePicker;
import java.net.URL;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javax.swing.JOptionPane;
import org.antonytun.bean.Medicamento;
import org.antonytun.bean.Proveedor;
import org.antonytun.db.Conexion;
import org.antonytun.system.Principal;


public class MedicamentoController implements Initializable{
    private Principal escenarioPrincipal;
    private DatePicker fecha;
    private enum operaciones{GUARDAR, ELIMINAR, ACTUALIZAR, NINGUNO}
    private operaciones tipoDeOperacion = operaciones.NINGUNO;
    private ObservableList <Medicamento> listaMedicamento;
    private ObservableList <Proveedor> listaProveedor;
    @FXML private GridPane grpFechaVencimiento;
    @FXML private TextField txtCodigoMedicamento;
    @FXML private TextField txtNombreMedicamento;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtStock;
    @FXML private TextField txtPrecioUnitario;
    @FXML private Button btnNuevo;
    @FXML private Button btnEliminar;
    @FXML private Button btnEditar;
    @FXML private Button btnReporte;
    @FXML private ComboBox cmbCodigoProveedor;
    @FXML private ImageView imgNuevo;
    @FXML private ImageView imgEditar;
    @FXML private ImageView imgEliminar;
    @FXML private ImageView imgReporte;
    @FXML private TableColumn colCodigoMedicamento;
    @FXML private TableColumn colFechaVencimiento;
    @FXML private TableColumn colDescripcion;
    @FXML private TableColumn colNombreMedicamento;
    @FXML private TableColumn colCodigoProveedor;
    @FXML private TableColumn colStock; 
    @FXML private TableColumn colPrecioUnitario; 
    @FXML private TableView tblMedicamentos;
    @Override
    public void initialize(URL url, ResourceBundle rb) {  
        fecha = new DatePicker(Locale.ENGLISH);
        fecha.setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        fecha.getCalendarView().todayButtonTextProperty().set("Today");
        fecha.getCalendarView().setShowWeeks(false);
        fecha.getStylesheets().add("/org/antonytun/resource/LaPatitaFelizCSS.css");
        grpFechaVencimiento.add(fecha, 1, 4);
        cargarDatos();
        cmbCodigoProveedor.setItems(getProveedor());
    } 
    public void cargarDatos(){
        tblMedicamentos.setItems(getMedicamento());
        colCodigoMedicamento.setCellValueFactory(new PropertyValueFactory<Medicamento,Integer>("codigoMedicamento"));
        colNombreMedicamento.setCellValueFactory(new PropertyValueFactory<Medicamento,String>("nombreMedicamento"));
        colCodigoProveedor.setCellValueFactory(new PropertyValueFactory<>("codigoProveedor"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<Medicamento,String>("descripcion"));
        colStock.setCellValueFactory(new PropertyValueFactory<Medicamento,String>("stock"));
        colPrecioUnitario.setCellValueFactory(new PropertyValueFactory<Medicamento,Integer>("precioUnitario"));
        colFechaVencimiento.setCellValueFactory(new PropertyValueFactory<Medicamento,Integer>("fechaVencimiento"));
    }
    public void seleccionarElemento(){
        if (tblMedicamentos.getSelectionModel() != null && tblMedicamentos.getSelectionModel().getSelectedItem() != null) {
        Medicamento medicamentoSeleccionado = (Medicamento) tblMedicamentos.getSelectionModel().getSelectedItem();
        txtCodigoMedicamento.setText(String.valueOf(((Medicamento)tblMedicamentos.getSelectionModel().getSelectedItem()).getCodigoMedicamento()));
        cmbCodigoProveedor.getSelectionModel().select(buscarProveedor(((Medicamento)tblMedicamentos.getSelectionModel().getSelectedItem()).getCodigoProveedor()));
        txtDescripcion.setText(((Medicamento)tblMedicamentos.getSelectionModel().getSelectedItem()).getDescripcion());
        txtNombreMedicamento.setText(((Medicamento)tblMedicamentos.getSelectionModel().getSelectedItem()).getNombreMedicamento());
        txtStock.setText(String.valueOf(medicamentoSeleccionado.getStock()));
        txtPrecioUnitario.setText(String.valueOf(medicamentoSeleccionado.getPrecioUnitario()));
        fecha.selectedDateProperty().set(((Medicamento)tblMedicamentos.getSelectionModel().getSelectedItem()).getFechaVencimiento());
        }
    }
      public void nuevo(){
        switch(tipoDeOperacion){
            case NINGUNO:
                activarControles();
                limpiarControles();
                btnNuevo.setText("GUARDAR");
                btnEliminar.setText("CANCELAR");
                btnEditar.setDisable(true);
                btnReporte.setDisable(true);
                imgNuevo.setImage(new Image("/org/antonytun/image/ImagenGuardar.png"));
                imgEliminar.setImage(new Image ("/org/antonytun/image/ImagenCancelar.png"));
                tblMedicamentos.setDisable(true);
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
                imgEliminar.setImage(new Image ("/org/antonytun/image/ImagenEliminar.png"));
                tblMedicamentos.setDisable(false);
                tipoDeOperacion = operaciones.NINGUNO;
                cargarDatos();
                break;
        }
    }
    public void guardar(){
        if(txtDescripcion.getText().isEmpty() || 
            cmbCodigoProveedor.getSelectionModel().getSelectedItem() == null ||
            txtNombreMedicamento.getText().isEmpty() ||
            txtStock.getText().isEmpty() ||
            txtPrecioUnitario.getText().isEmpty() ||
            fecha.getSelectedDate() == null ) {
                JOptionPane.showMessageDialog(null, "Ingrese La Información Completa", "Campos Vacios", JOptionPane.ERROR_MESSAGE);
                return;
        }
        try {
            int stock = Integer.parseInt(txtStock.getText());
            float precio = Float.parseFloat(txtPrecioUnitario.getText());
   
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "El Stock y  El Precio Unitario deben ser valores numéricos.");
            return;
        }

        Medicamento registro = new Medicamento();
        registro.setDescripcion(txtDescripcion.getText());
        registro.setFechaVencimiento(fecha.getSelectedDate());
        Proveedor proveedorSeleccionado = (Proveedor) cmbCodigoProveedor.getSelectionModel().getSelectedItem();
        registro.setCodigoProveedor(proveedorSeleccionado.getCodigoProveedor());
        registro.setNombreMedicamento(txtNombreMedicamento.getText());
        registro.setStock(Integer.parseInt(txtStock.getText()));
        registro.setPrecioUnitario(Float.parseFloat(txtPrecioUnitario.getText()));

        try{
            PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_AgregarMedicamento(?, ?, ?, ?, ?,?)}");
            procedimiento.setString(1, registro.getNombreMedicamento());
            procedimiento.setString(2, registro.getDescripcion());
            procedimiento.setInt(3, registro.getStock());
            procedimiento.setFloat(4, registro.getPrecioUnitario());
            procedimiento.setDate(5, new java.sql.Date(registro.getFechaVencimiento().getTime()));  
            procedimiento.setInt(6, registro.getCodigoProveedor());
            procedimiento.execute();
            listaMedicamento.add(registro);
        }catch(Exception e){
            e.printStackTrace();
        }
    }
    public void eliminar(){
        switch(tipoDeOperacion){
            case GUARDAR:
                desactivarControles();
                limpiarControles();
                btnNuevo.setText("GUARDAR");
                btnEliminar.setText("CANCELAR");
                btnEditar.setDisable(false);
                btnReporte.setDisable(false);
                imgNuevo.setImage(new Image("/org/antonytun/image/ImagenGuardar.png"));
                imgEliminar.setImage(new Image ("/org/antonytun/image/ImagenCancelar.png"));
                tipoDeOperacion = operaciones.NINGUNO;
                break;
            default:
                if(tblMedicamentos.getSelectionModel().getSelectedItem() != null){
                    int respuesta = JOptionPane.showConfirmDialog(null,"¿Está seguro de eliminar el registro?", "Eliminar Medicamento", JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE);
                    if (respuesta == JOptionPane.YES_OPTION){
                        try{
                            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EliminarMedicamento(?)}");
                            procedimiento.setInt(1, (((Medicamento)tblMedicamentos.getSelectionModel().getSelectedItem()).getCodigoMedicamento()));
                            procedimiento.execute();
                            listaMedicamento.remove(tblMedicamentos.getSelectionModel().getSelectedIndex());
                            limpiarControles();
                        }catch(Exception e){
                            e.printStackTrace();
                        }
                    }
                }else{
                    JOptionPane.showMessageDialog(null, "Debe Seleccionar un elemento");
                }
        }
    } 
    public void editar (){
        switch (tipoDeOperacion){
            case NINGUNO:
                if(tblMedicamentos.getSelectionModel().getSelectedItem() != null){
                    btnNuevo.setDisable(true);
                    btnEliminar.setDisable(true);
                    btnEditar.setText("ACTUALIZAR");
                    btnReporte.setText("CANCELAR");
                    imgEditar.setImage(new Image("/org/antonytun/image/ImagenActualizar.png"));
                    imgReporte.setImage(new Image("/org/antonytun/image/ImagenCancelar.png"));
                    activarControles();
                    tipoDeOperacion = operaciones.ACTUALIZAR;
                }else{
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
    
    public void actualizar(){
        try{
            PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call EditarMedicamento(?,?,?,?,?,?,?)}");
            Medicamento registro = (Medicamento) tblMedicamentos.getSelectionModel().getSelectedItem();
            registro.setDescripcion(txtDescripcion.getText());
            registro.setNombreMedicamento(txtNombreMedicamento.getText());
            registro.setStock(Integer.parseInt(txtStock.getText()));
            registro.setPrecioUnitario(Float.parseFloat(txtPrecioUnitario.getText()));
            registro.setFechaVencimiento(fecha.getSelectedDate());
            procedimiento.setInt(1, registro.getCodigoMedicamento());
            procedimiento.setString(2, registro.getNombreMedicamento());
            procedimiento.setString(3, registro.getDescripcion());
            procedimiento.setInt(4, registro.getStock());
            procedimiento.setFloat(5, registro.getPrecioUnitario());
            procedimiento.setDate(6, new java.sql.Date(registro.getFechaVencimiento().getTime())); 
            procedimiento.setInt(7, registro.getCodigoProveedor());
            procedimiento.execute();  
        }catch(Exception e){
            e.printStackTrace();
        }
    }
    public void generarReporte(){
        switch(tipoDeOperacion){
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
                imgReporte.setImage(new Image ("/org/antonytun/image/ImagenReporte.png"));
                tipoDeOperacion = MedicamentoController.operaciones.NINGUNO;
                break;
        }
    }
    
    public Proveedor buscarProveedor(int codigoProveedor) {
    Proveedor resultado = null;
    try {
        java.sql.PreparedStatement procedimiento = (java.sql.PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_BuscarProveedor(?)}");
        procedimiento.setInt(1, codigoProveedor);
        ResultSet registro = procedimiento.executeQuery();

        while (registro.next()) {
            resultado = new Proveedor(
                registro.getInt("codigoProveedor"),
                registro.getString("nombreProveedor"),
                registro.getString("apellidoProveedor"),
                registro.getString("telefonoProveedor"),
                registro.getString("correoProveedor"));
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return resultado;
}
    
    public ObservableList<Medicamento> getMedicamento(){
        ArrayList<Medicamento> lista = new ArrayList<Medicamento>();
        try{
            java.sql.PreparedStatement procedimiento =(java.sql.PreparedStatement) Conexion.getInstance().getConexion().prepareCall("{call sp_ListarMedicamentos}");
            ResultSet resultado = procedimiento.executeQuery();
            while(resultado.next()){
                lista.add(new Medicamento(resultado.getInt("codigoMedicamento"),
                               resultado.getString("nombreMedicamento"),
                               resultado.getString("descripcion"),
                               resultado.getInt("stock"),
                               resultado.getFloat("precioUnitario"),
                               resultado.getDate("fechaVencimiento"),
                               resultado.getInt("codigoProveedor")));
            }     
        }catch(Exception e){
            e.printStackTrace();
        } 
        return listaMedicamento = FXCollections.observableArrayList(lista);
    }
    
    public ObservableList<Proveedor> getProveedor(){
        ArrayList<Proveedor> lista = new ArrayList<Proveedor>();
        try{
            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_ListarProveedores}");
            ResultSet resultado = procedimiento.executeQuery();
            while(resultado.next()){
                lista.add(new Proveedor(resultado.getInt("codigoProveedor"),
                               resultado.getString("nombreProveedor"),
                               resultado.getString("apellidoProveedor"),
                               resultado.getString("telefonoProveedor"),
                               resultado.getString("correoProveedor")));
            } 
        }catch(Exception e){
            e.printStackTrace();
        }
        return listaProveedor = FXCollections.observableArrayList(lista);
    }
    
    public void desactivarControles(){
        txtCodigoMedicamento.setEditable(false);
        txtNombreMedicamento.setEditable(false);
        txtDescripcion.setEditable(false);
        txtStock.setEditable(false);
        txtPrecioUnitario.setEditable(false);
        cmbCodigoProveedor.setEditable(false);
    }
    
    public void activarControles(){
        txtCodigoMedicamento.setEditable(false);
        txtNombreMedicamento.setEditable(true);
        txtDescripcion.setEditable(true);
        txtStock.setEditable(true);
        txtPrecioUnitario.setEditable(true);
        cmbCodigoProveedor.setEditable(false);
    }
    
    public void limpiarControles(){
        txtCodigoMedicamento.clear();
        txtNombreMedicamento.clear();
        txtDescripcion.clear();
        txtStock.clear();
        txtPrecioUnitario.clear();
    }
    
    public Principal getEscenarioPrincipal() {
        return escenarioPrincipal;
    }

    public void setEscenarioPrincipal(Principal escenarioPrincipal) {
        this.escenarioPrincipal = escenarioPrincipal;
    }
    public void ventanaModulos(){
        escenarioPrincipal.ventanaModulos();
    }
}
