package org.antonytun.controller;

import com.mysql.jdbc.PreparedStatement;
import eu.schudt.javafx.controls.calendar.DatePicker;
import java.net.URL;
//import java.sql.Date;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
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
import org.antonytun.bean.Cliente;
import org.antonytun.bean.Empleado;
import org.antonytun.bean.Factura;
import org.antonytun.db.Conexion;
import org.antonytun.system.Principal;


public class FacturaController implements Initializable{
    private Principal escenarioPrincipal;
    private DatePicker fecha;
    private ObservableList <Cliente> listaCliente;
    private ObservableList <Empleado> listaEmpleado;
    private ObservableList <Factura> listaFactura;
    private enum operaciones{GUARDAR, ELIMINAR, ACTUALIZAR, NINGUNO}
    private operaciones tipoDeOperacion = operaciones.NINGUNO;
    @FXML private GridPane grpFechaEmision;
    @FXML private TextField txtCodigoFactura;
    @FXML private TextField txtTotal;
    @FXML private Button btnNuevo;
    @FXML private Button btnEliminar;
    @FXML private Button btnEditar;
    @FXML private Button btnReporte;
    @FXML private ComboBox cmbMetodoPago;
    @FXML private ComboBox cmbCodigoCliente;
    @FXML private ComboBox cmbCodigoEmpleado;
    @FXML private ImageView imgNuevo;
    @FXML private ImageView imgEditar;
    @FXML private ImageView imgEliminar;
    @FXML private ImageView imgReporte;
    @FXML private TableColumn colCodigoFactura;
    @FXML private TableColumn colFechaEmision;
    @FXML private TableColumn colTotal;
    @FXML private TableColumn colMetodoPago;
    @FXML private TableColumn colCodigoCliente;
    @FXML private TableColumn colCodigoEmpleado;     
    @FXML private TableView tblFacturas;
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        fecha = new DatePicker(Locale.ENGLISH);
        fecha.setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        fecha.getCalendarView().todayButtonTextProperty().set("Today");
        fecha.getCalendarView().setShowWeeks(false);
        fecha.getStylesheets().add("/org/antonytun/resource/LaPatitaFelizCSS.css");
        grpFechaEmision.add(fecha, 1, 3);
        cmbCodigoCliente.setItems(getCliente());
        cmbCodigoEmpleado.setItems(getEmpleado());
        cmbMetodoPago.getItems().addAll("Efectivo", "Trajeta", "Transferencia");
        cargarDatos();
    }
    public void cargarDatos(){
        tblFacturas.setItems(getFactura());
        colCodigoFactura.setCellValueFactory(new PropertyValueFactory<Factura,Integer>("codigoFactura"));
        colFechaEmision.setCellValueFactory(new PropertyValueFactory<Factura,String>("fechaEmision"));
        colTotal.setCellValueFactory(new PropertyValueFactory<Factura,String>("total"));
        colMetodoPago.setCellValueFactory(new PropertyValueFactory<Factura,String>("metodoPago"));
        colCodigoCliente.setCellValueFactory(new PropertyValueFactory<Cliente,String>("codigoCliente"));
        colCodigoEmpleado.setCellValueFactory(new PropertyValueFactory<Empleado,String>("codigoEmpleado"));  
    }
    
    public void seleccionarElemento(){
        if (tblFacturas.getSelectionModel() != null && tblFacturas.getSelectionModel().getSelectedItem() != null) {
        Factura metodoPagoseleccionada = (Factura) tblFacturas.getSelectionModel().getSelectedItem();
        Factura facturaSeleccionada = (Factura) tblFacturas.getSelectionModel().getSelectedItem();
        txtCodigoFactura.setText(String.valueOf(((Factura)tblFacturas.getSelectionModel().getSelectedItem()).getCodigoFactura()));
        txtTotal.setText(String.valueOf(facturaSeleccionada.getTotal()));
        cmbCodigoCliente.getSelectionModel().select(buscarCliente(((Factura)tblFacturas.getSelectionModel().getSelectedItem()).getCodigoCliente()));
        cmbCodigoEmpleado.getSelectionModel().select(buscarEmpleado(((Factura)tblFacturas.getSelectionModel().getSelectedItem()).getCodigoEmpleado()));
        cmbMetodoPago.getSelectionModel().select(metodoPagoseleccionada.getMetodoPago());
        String metodoPagoSeleccionado = (String) cmbMetodoPago.getSelectionModel().getSelectedItem();
        fecha.selectedDateProperty().set(((Factura)tblFacturas.getSelectionModel().getSelectedItem()).getFechaEmision());
        }    
    }
    public void nuevo(){
        switch(tipoDeOperacion){
            case NINGUNO:
                activarControles();
                limpiarControles();
                btnNuevo.setText("GUARDADR");
                btnEliminar.setText("CANCELAR");
                btnEditar.setDisable(true);
                btnReporte.setDisable(true);
                imgNuevo.setImage(new Image("/org/antonytun/image/ImagenGuardar.png"));
                imgEliminar.setImage(new Image ("/org/antonytun/image/ImagenCancelar.png"));
                tblFacturas.setDisable(true);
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
                tblFacturas.setDisable(false);
                tipoDeOperacion = operaciones.NINGUNO;
                cargarDatos();
                break;
        }
    }
    
    public void guardar(){
        if(
            txtTotal.getText().isEmpty() || 
            cmbMetodoPago.getSelectionModel().getSelectedItem() == null ||
            cmbCodigoCliente.getSelectionModel().getSelectedItem() == null ||
            cmbCodigoEmpleado.getSelectionModel().getSelectedItem() == null || 
            fecha.getSelectedDate() == null ){
                JOptionPane.showMessageDialog(null, "Ingrese La Información Completa", "Campos Vacios", JOptionPane.ERROR_MESSAGE);
                return;
        }
        float total = 0;
        try {
            total = Float.parseFloat(txtTotal.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "El campo 'Total' debe contener solo números", "Ingrese de nuevo la Informacion", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Factura registro = new Factura();
        registro.setTotal(Float.parseFloat(txtTotal.getText()));
        registro.setFechaEmision(fecha.getSelectedDate());
        registro.setMetodoPago(cmbMetodoPago.getSelectionModel().getSelectedItem().toString());
        Cliente clienteSeleccionado = (Cliente) cmbCodigoCliente.getSelectionModel().getSelectedItem();
        registro.setCodigoCliente(clienteSeleccionado.getCodigoCliente());
        Empleado empleadoSeleccionado = (Empleado) cmbCodigoEmpleado.getSelectionModel().getSelectedItem();
        registro.setCodigoEmpleado(empleadoSeleccionado.getCodigoEmpleado());
        try{
            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_AgregarFactura(?,?,?,?,?)}");
            procedimiento.setDate(1, new java.sql.Date(registro.getFechaEmision().getTime()));
            procedimiento.setFloat(2, registro.getTotal());
            procedimiento.setString(3, registro.getMetodoPago());
            procedimiento.setInt(4, registro.getCodigoCliente());
            procedimiento.setInt(5, registro.getCodigoEmpleado());
            procedimiento.execute();
            listaFactura.add(registro);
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
                if(tblFacturas.getSelectionModel().getSelectedItem() != null){
                    int respuesta = JOptionPane.showConfirmDialog(null,"¿Está seguro de eliminar el registro?", "Eliminar Factura", JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE);
                    if (respuesta == JOptionPane.YES_OPTION){
                        try{
                            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EliminarFactura(?)}");
                            procedimiento.setInt(1, (((Factura)tblFacturas.getSelectionModel().getSelectedItem()).getCodigoFactura()));
                            procedimiento.execute();
                            listaFactura.remove(tblFacturas.getSelectionModel().getSelectedIndex());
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
                if(tblFacturas.getSelectionModel().getSelectedItem() != null){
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
            PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EditarFactura(?,?,?,?,?,?)}");
            Factura registro = (Factura) tblFacturas.getSelectionModel().getSelectedItem();
            registro.setTotal(Float.parseFloat(txtTotal.getText()));
            registro.setMetodoPago((String) cmbMetodoPago.getSelectionModel().getSelectedItem());
            registro.setFechaEmision(fecha.getSelectedDate());
            procedimiento.setInt(1, registro.getCodigoFactura());
            procedimiento.setDate(2, new java.sql.Date(registro.getFechaEmision().getTime()));
            procedimiento.setFloat(3, registro.getTotal());
            procedimiento.setString(4, registro.getMetodoPago());
            procedimiento.setInt(5, registro.getCodigoCliente()); 
            procedimiento.setInt(6, registro.getCodigoEmpleado());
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
                tipoDeOperacion = FacturaController.operaciones.NINGUNO;
                break;
        }
    }
    public Empleado buscarEmpleado(int codigoEmpleado){
        Empleado resultado = null;
        try {
           PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_BuscarEmpleado(?)}");
           procedimiento.setInt(1, codigoEmpleado);
           ResultSet registro = procedimiento.executeQuery();
           while (registro.next()){
               resultado = new Empleado( registro.getInt("codigoEmpleado"),
                       registro.getString("nombreEmpleado"),
                       registro.getString("apellidoEmpleado"),
                       registro.getString("cargo"),
                       registro.getString("telefonoEmpleado"),
                       registro.getString("correoEmpleado"));
           }
        }catch(Exception e){
            e.printStackTrace();
        }
        return resultado;
    }
     public Cliente buscarCliente(int codigoCliente){
        Cliente resultado = null;
        try {
           PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_BuscarCliente(?)}");
           procedimiento.setInt(1, codigoCliente);
           ResultSet registro = procedimiento.executeQuery();
           while (registro.next()){
               resultado = new Cliente( registro.getInt("codigoCliente"),
                       registro.getString("nombreCliente"),
                       registro.getString("apellidoCliente"),
                       registro.getString("telefonoCliente"),
                       registro.getString("direccionCliente"),
                       registro.getString("correoCliente"),
                       registro.getDate("fechaRegistro"));
           }
        }catch(Exception e){
            e.printStackTrace();
        }
        return resultado;
    }
    public ObservableList<Factura> getFactura(){
        ArrayList<Factura> lista = new ArrayList<Factura>();
        try{
            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_ListarFacturas}");
            ResultSet resultado = procedimiento.executeQuery();
            while(resultado.next()){
                lista.add(new Factura(resultado.getInt("codigoFactura"),
                               resultado.getDate("fechaEmision"),
                               resultado.getFloat("total"),
                               resultado.getString("metodoPago"),
                               resultado.getInt("codigoCliente"),
                               resultado.getInt("codigoEmpleado")));
            }     
        }catch(Exception e){
            e.printStackTrace();
        } 
        return listaFactura = FXCollections.observableArrayList(lista);
    }
    
    public ObservableList<Cliente> getCliente(){
        ArrayList<Cliente> lista = new ArrayList<Cliente>();
        try{
            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_ListarClientes}");
            ResultSet resultado = procedimiento.executeQuery();
            while(resultado.next()){
                lista.add(new Cliente(resultado.getInt("codigoCliente"),
                               resultado.getString("nombreCliente"),
                               resultado.getString("apellidoCliente"),
                               resultado.getString("telefonoCliente"),
                               resultado.getString("direccionCliente"),
                               resultado.getString("correoCliente"),
                               resultado.getDate("fechaRegistro")));
            }     
        }catch(Exception e){
            e.printStackTrace();
        } 
        return listaCliente = FXCollections.observableArrayList(lista);
    }
    public ObservableList<Empleado> getEmpleado(){
        ArrayList<Empleado> lista = new ArrayList<Empleado>();
        try{
            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_ListarEmpleados}");
            ResultSet resultado = procedimiento.executeQuery();
            while(resultado.next()){
                lista.add(new Empleado(resultado.getInt("codigoEmpleado"),
                               resultado.getString("nombreEmpleado"),
                               resultado.getString("apellidoEmpleado"),
                               resultado.getString("cargo"),
                               resultado.getString("telefonoEmpleado"),
                               resultado.getString("correoEmpleado")));
            } 
        }catch(Exception e){
            e.printStackTrace();
        }
        return listaEmpleado = FXCollections.observableArrayList(lista);
    }
    
    public void desactivarControles(){
        txtCodigoFactura.setEditable(false);
        txtTotal.setEditable(false);
        cmbMetodoPago.setEditable(false);
        cmbCodigoCliente.setEditable(false);
        cmbCodigoEmpleado.setEditable(false);
    }
    
    public void activarControles(){
        txtCodigoFactura.setEditable(false);
        txtTotal.setEditable(true);
        cmbMetodoPago.setEditable(false);
        cmbCodigoCliente.setEditable(false);
        cmbCodigoEmpleado.setEditable(false);
    }
    
    public void limpiarControles(){
        txtCodigoFactura.clear();
        txtTotal.clear();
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
