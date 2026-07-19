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
import org.antonytun.bean.Compra;
import org.antonytun.bean.Proveedor;
import org.antonytun.system.Principal;
import org.antonytun.db.Conexion;


public class CompraController implements Initializable {
    private Principal escenarioPrincipal;
    private DatePicker fecha;
    private ObservableList <Proveedor> listaProveedor;
    private ObservableList <Compra> listaCompra;
    private enum operaciones{GUARDAR, ELIMINAR, ACTUALIZAR, NINGUNO}
    private operaciones tipoDeOperacion = operaciones.NINGUNO;
    @FXML private GridPane grpFechaCompra;
    @FXML private TextField txtCodigoCompra;
    @FXML private TextField txtTotal;
    @FXML private TextField txtDetalle;
    @FXML private Button btnNuevo;
    @FXML private Button btnEliminar;
    @FXML private Button btnEditar;
    @FXML private Button btnReporte;
    @FXML private ComboBox cmbCodigoProveedor;
    @FXML private ImageView imgNuevo;
    @FXML private ImageView imgEditar;
    @FXML private ImageView imgEliminar;
    @FXML private ImageView imgReporte;
    @FXML private TableColumn colCodigoCompra;
    @FXML private TableColumn colFechaCompra;
    @FXML private TableColumn colTotal;
    @FXML private TableColumn colDetalle;
    @FXML private TableColumn colCodigoProveedor;
    @FXML private TableView tblCompras;
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        fecha = new DatePicker(Locale.ENGLISH);
        fecha.setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        fecha.getCalendarView().todayButtonTextProperty().set("Today");
        fecha.getCalendarView().setShowWeeks(false);
        fecha.getStylesheets().add("/org/antonytun/resource/LaPatitaFelizCSS.css");
        grpFechaCompra.add(fecha, 1, 3);
        cargarDatos();
        cmbCodigoProveedor.setItems(getProveedor());
    }
    public void cargarDatos(){
        tblCompras.setItems(getCompra());
        colCodigoCompra.setCellValueFactory(new PropertyValueFactory<Compra,Integer>("codigoCompra"));
        colFechaCompra.setCellValueFactory(new PropertyValueFactory<Compra,Date>("fechaCompra"));
        colTotal.setCellValueFactory(new PropertyValueFactory<Compra,String>("total"));
        colDetalle.setCellValueFactory(new PropertyValueFactory<Compra,String>("detalle"));
        colCodigoProveedor.setCellValueFactory(new PropertyValueFactory<Compra,Integer>("codigoProveedor"));
    }
    public void seleccionarElemento(){
        if (tblCompras.getSelectionModel() != null && tblCompras.getSelectionModel().getSelectedItem() != null) {
        Compra citaSeleccionada = (Compra) tblCompras.getSelectionModel().getSelectedItem();
        txtCodigoCompra.setText(String.valueOf(((Compra)tblCompras.getSelectionModel().getSelectedItem()).getCodigoCompra()));
        cmbCodigoProveedor.getSelectionModel().select(buscarProveedor(((Compra)tblCompras.getSelectionModel().getSelectedItem()).getCodigoProveedor()));     
        txtTotal.setText(String.valueOf(((Compra)tblCompras.getSelectionModel().getSelectedItem()).getTotal()));
        txtDetalle.setText(String.valueOf(((Compra)tblCompras.getSelectionModel().getSelectedItem()).getDetalle()));
        fecha.selectedDateProperty().set(((Compra)tblCompras.getSelectionModel().getSelectedItem()).getFechaCompra());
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
                tblCompras.setDisable(true);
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
                tblCompras.setDisable(false);
                tipoDeOperacion = operaciones.NINGUNO;
                cargarDatos();
                break;
        }
    }
    
    public void guardar(){
        if(txtTotal.getText().isEmpty() || 
            cmbCodigoProveedor.getSelectionModel().getSelectedItem() == null ||
            txtDetalle.getText().isEmpty() || 
            fecha.getSelectedDate() == null ) {
                JOptionPane.showMessageDialog(null, "Ingrese La Información Completa", "Campos Vacios", JOptionPane.ERROR_MESSAGE);
                return;
        }
        Compra registro = new Compra();
        registro.setDetalle(txtDetalle.getText());
        registro.setFechaCompra(fecha.getSelectedDate());
        Proveedor proveedorSeleccionado =(Proveedor) cmbCodigoProveedor.getSelectionModel().getSelectedItem();
        registro.setCodigoProveedor(proveedorSeleccionado.getCodigoProveedor());
        registro.setTotal(Float.parseFloat(txtTotal.getText()));
        try{
            PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_AgregarCompras(?, ?, ?, ?)}");
            procedimiento.setDate(1, new java.sql.Date(registro.getFechaCompra().getTime()));
            procedimiento.setFloat(2, registro.getTotal());
            procedimiento.setString(3, registro.getDetalle());
            procedimiento.setInt(4, registro.getCodigoProveedor());
            procedimiento.execute();
            listaCompra.add(registro);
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
                if(tblCompras.getSelectionModel().getSelectedItem() != null){
                    int respuesta = JOptionPane.showConfirmDialog(null,"¿Está seguro de eliminar el registro?", "Eliminar Compra", JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE);
                    if (respuesta == JOptionPane.YES_OPTION){
                        try{
                            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EliminarCompra(?)}");
                            procedimiento.setInt(1, (((Compra)tblCompras.getSelectionModel().getSelectedItem()).getCodigoCompra()));
                            procedimiento.execute();
                            listaCompra.remove(tblCompras.getSelectionModel().getSelectedIndex());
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
                if(tblCompras.getSelectionModel().getSelectedItem() != null){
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
            PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EditarCompra(?,?,?,?,?)}");
            Compra registro = (Compra) tblCompras.getSelectionModel().getSelectedItem();
            registro.setTotal(Float.parseFloat(txtTotal.getText()));
            registro.setDetalle(txtDetalle.getText());
            registro.setFechaCompra(fecha.getSelectedDate());
            procedimiento.setInt(1, registro.getCodigoCompra());
            procedimiento.setDate(2, new java.sql.Date(registro.getFechaCompra().getTime()));
            procedimiento.setFloat(3, registro.getTotal());
            procedimiento.setString(4, registro.getDetalle());
            procedimiento.setInt(5, registro.getCodigoProveedor()); 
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
                tipoDeOperacion = CompraController.operaciones.NINGUNO;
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
    
    public ObservableList<Compra> getCompra(){
        ArrayList<Compra> lista = new ArrayList<Compra>();
        try{
            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_ListarCompras}");
            ResultSet resultado = procedimiento.executeQuery();
            while(resultado.next()){
                lista.add(new Compra(resultado.getInt("codigoCompra"),
                               resultado.getDate("fechaCompra"),
                               resultado.getFloat("total"),
                               resultado.getString("detalle"),
                               resultado.getInt("codigoProveedor")));
            } 
        }catch(Exception e){
            e.printStackTrace();
        }
        return listaCompra = FXCollections.observableArrayList(lista);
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
        txtCodigoCompra.setEditable(false);
        txtTotal.setEditable(false);
        txtDetalle.setEditable(false);
        cmbCodigoProveedor.setEditable(false);
    }
    
    public void activarControles(){
        txtCodigoCompra.setEditable(false);
        txtTotal.setEditable(true);
        txtDetalle.setEditable(true);
        cmbCodigoProveedor.setEditable(false);
    }
    
    public void limpiarControles(){
        txtCodigoCompra.clear();
        txtTotal.clear();
        txtDetalle.clear();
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
