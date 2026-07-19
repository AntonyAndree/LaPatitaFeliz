package org.antonytun.controller;

import eu.schudt.javafx.controls.calendar.DatePicker;
import java.net.URL;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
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
import javafx.scene.layout.GridPane;
import javax.swing.JOptionPane;
import org.antonytun.bean.Cliente;
import org.antonytun.db.Conexion;
import org.antonytun.report.GenerarReporte;
import org.antonytun.system.Principal;


public class ClienteController implements Initializable{
    private Principal escenarioPrincipal;
    private enum operaciones{GUARDAR, ELIMINAR, ACTUALIZAR, NINGUNO}
    private operaciones tipoDeOperacion = operaciones.NINGUNO;
    private ObservableList <Cliente> listaCliente;
    private DatePicker fecha;
    @FXML private GridPane grpFechaRegistro;
    @FXML private TextField txtDireccionCliente;
    @FXML private TextField txtCodigoCliente;
    @FXML private TextField txtApellidoCliente;
    @FXML private TextField txtNombreCliente;
    @FXML private TextField txtTelefonoCliente;
    @FXML private TextField txtCorreoCliente;
    @FXML private Button btnNuevo;
    @FXML private Button btnEliminar;
    @FXML private Button btnEditar;
    @FXML private Button btnReporte;
    @FXML private ImageView imgNuevo;
    @FXML private ImageView imgEditar;
    @FXML private ImageView imgEliminar;
    @FXML private ImageView imgReporte;
    @FXML private TableColumn colCodigoCliente;
    @FXML private TableColumn colNombreCliente;
    @FXML private TableColumn colApellidoCliente;
    @FXML private TableColumn colTelefonoCliente;
    @FXML private TableColumn colDireccionCliente;
    @FXML private TableColumn colCorreoCliente;
    @FXML private TableColumn colFechaRegistro;
    @FXML private TableView tblClientes;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        fecha = new DatePicker(Locale.ENGLISH);
        fecha.setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        fecha.getCalendarView().todayButtonTextProperty().set("Today");
        fecha.getCalendarView().setShowWeeks(false);
        fecha.getStylesheets().add("/org/antonytun/resource/LaPatitaFelizCSS.css");
        grpFechaRegistro.add(fecha, 2, 3);
        txtTelefonoCliente.setTextFormatter(new TextFormatter<String>(change -> {
            String limitarTelefono = change.getControlNewText();
                if (limitarTelefono.matches("\\d{0,8}")) {
                    return change;
                }else {
                    return null;
            }
        }));
        cargarDatos();
       
    }

    public void cargarDatos(){
        tblClientes.setItems(getCliente());
        colCodigoCliente.setCellValueFactory(new PropertyValueFactory<Cliente,Integer>("codigoCliente"));
        colNombreCliente.setCellValueFactory(new PropertyValueFactory<Cliente,String>("nombreCliente"));
        colApellidoCliente.setCellValueFactory(new PropertyValueFactory<Cliente,String>("apellidoCliente"));
        colTelefonoCliente.setCellValueFactory(new PropertyValueFactory<Cliente,String>("telefonoCliente"));
        colDireccionCliente.setCellValueFactory(new PropertyValueFactory<Cliente,String>("direccionCliente"));
        colCorreoCliente.setCellValueFactory(new PropertyValueFactory<Cliente,String>("correoCliente"));
        colFechaRegistro.setCellValueFactory(new PropertyValueFactory<Cliente,Date>("fechaRegistro"));
    }
    
    public void seleccionarElemento(){       
        Cliente clienteSeleccionado = (Cliente) tblClientes.getSelectionModel().getSelectedItem();
        txtCodigoCliente.setText(String.valueOf(((Cliente)tblClientes.getSelectionModel().getSelectedItem()).getCodigoCliente()));
        txtNombreCliente.setText(((Cliente)tblClientes.getSelectionModel().getSelectedItem()).getNombreCliente());
        txtApellidoCliente.setText(((Cliente)tblClientes.getSelectionModel().getSelectedItem()).getApellidoCliente());
        txtTelefonoCliente.setText(((Cliente)tblClientes.getSelectionModel().getSelectedItem()).getTelefonoCliente());
        txtDireccionCliente.setText(((Cliente)tblClientes.getSelectionModel().getSelectedItem()).getDireccionCliente());
        txtCorreoCliente.setText(((Cliente)tblClientes.getSelectionModel().getSelectedItem()).getCorreoCliente());
        fecha.selectedDateProperty().set(((Cliente)tblClientes.getSelectionModel().getSelectedItem()).getFechaRegistro());  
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
                tblClientes.setDisable(true);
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
                tblClientes.setDisable(false);
                tipoDeOperacion = operaciones.NINGUNO;
                cargarDatos();
                break;
        }
    }
    
    public void guardar(){
        if(txtNombreCliente.getText().isEmpty() || 
            txtApellidoCliente.getText().isEmpty() || 
            txtTelefonoCliente.getText().isEmpty() || 
            txtDireccionCliente.getText().isEmpty() || 
            txtCorreoCliente.getText().isEmpty() || 
            fecha.getSelectedDate() == null){
                JOptionPane.showMessageDialog(null, "Ingrese La Información Completa", "Campos Vacios", JOptionPane.ERROR_MESSAGE);
                return;
        }
        Cliente registro = new Cliente();
//        registro.setCodigoCliente(Integer.parseInt(txtCodigoCliente.getText()));
        registro.setNombreCliente(txtNombreCliente.getText());
        registro.setApellidoCliente(txtApellidoCliente.getText());
        registro.setTelefonoCliente(txtTelefonoCliente.getText());
        registro.setDireccionCliente(txtDireccionCliente.getText());
        registro.setCorreoCliente(txtCorreoCliente.getText());
        registro.setFechaRegistro(fecha.getSelectedDate());
        try{
            PreparedStatement procedimiento = Conexion.getInstance().getConexion().prepareCall("{call sp_AgregarCliente (?, ?, ?, ?, ?, ?)}");
            procedimiento.setString(1, registro.getNombreCliente());
            procedimiento.setString(2, registro.getApellidoCliente());
            procedimiento.setString(3, registro.getTelefonoCliente());
            procedimiento.setString(4, registro.getDireccionCliente());
            procedimiento.setString(5, registro.getCorreoCliente());
            procedimiento.setDate(6, new java.sql.Date(registro.getFechaRegistro().getTime()));
            procedimiento.execute();
            listaCliente.add(registro);
        }catch(Exception e){
            e.printStackTrace();
        }
    }
    
    public void eliminar(){
    int respuesta=JOptionPane.showConfirmDialog(null,"¿Está seguro de eliminar el registro?","Eliminar Cliente",JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE);
    if(respuesta==JOptionPane.YES_OPTION){
        try{
            PreparedStatement procedimiento=Conexion.getInstance().getConexion().prepareCall("{call sp_EliminarCliente (?)}");
            procedimiento.setInt(1,((Cliente)tblClientes.getSelectionModel().getSelectedItem()).getCodigoCliente());
            procedimiento.execute();
            listaCliente.remove(tblClientes.getSelectionModel().getSelectedIndex());
            limpiarControles();
        }catch(Exception e){
            e.printStackTrace();
        }
    }
}

    public void editar (){
        switch (tipoDeOperacion){
            case NINGUNO:
                if(tblClientes.getSelectionModel().getSelectedItem() != null){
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
            PreparedStatement procedimiento = Conexion.getInstance().getConexion().prepareCall("{call sp_EditarCliente(?,?,?,?,?,?,?)}");
            Cliente registro = (Cliente) tblClientes.getSelectionModel().getSelectedItem();
            registro.setNombreCliente(txtNombreCliente.getText());
            registro.setApellidoCliente(txtApellidoCliente.getText());
            registro.setTelefonoCliente(txtTelefonoCliente.getText());
            registro.setCorreoCliente(txtCorreoCliente.getText());
            registro.setFechaRegistro(fecha.getSelectedDate());
            procedimiento.setInt(1, registro.getCodigoCliente());
            procedimiento.setString(2, registro.getNombreCliente());
            procedimiento.setString(3, registro.getApellidoCliente());
            procedimiento.setString(4, registro.getTelefonoCliente());
            procedimiento.setString(5, registro.getDireccionCliente());
            procedimiento.setString(6, registro.getCorreoCliente());
            procedimiento.setDate(7, new java.sql.Date(registro.getFechaRegistro().getTime()));
            procedimiento.execute();  
        }catch(Exception e){
            e.printStackTrace();
        }
    }
    
    
    public void generarReporte(){
        switch(tipoDeOperacion){
            case NINGUNO:
                imprimirReporte();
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
                tipoDeOperacion = operaciones.NINGUNO;
                break;
        }
    }
    
    public void imprimirReporte(){
        Map parametros = new HashMap();
        parametros.put("codigoCliente", null);
        GenerarReporte.mostrarReporte("ReporteClientes.jasper", "Reporte de Clientes", parametros);
    }
    
    public ObservableList<Cliente> getCliente(){
        ArrayList<Cliente> lista = new ArrayList<Cliente>();
        try{
            PreparedStatement procedimiento = Conexion.getInstance().getConexion().prepareCall("{call sp_ListarClientes}");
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
    
    public void desactivarControles(){
        txtCodigoCliente.setEditable(false);
        txtNombreCliente.setEditable(false);
        txtApellidoCliente.setEditable(false);
        txtTelefonoCliente.setEditable(false);
        txtDireccionCliente.setEditable(false);
        txtCorreoCliente.setEditable(false);
    }
    
    public void activarControles(){
        txtCodigoCliente.setEditable(false);
        txtNombreCliente.setEditable(true);
        txtApellidoCliente.setEditable(true);
        txtTelefonoCliente.setEditable(true);
        txtDireccionCliente.setEditable(true);
        txtCorreoCliente.setEditable(true);
    }
    
    public void limpiarControles(){
        txtCodigoCliente.clear();
        txtNombreCliente.clear();
        txtApellidoCliente.clear();
        txtTelefonoCliente.clear();
        txtDireccionCliente.clear();
        txtCorreoCliente.clear();
    }
    
    public Principal getEscenarioPrincipal() {
        return escenarioPrincipal;
    }

    public void setEscenarioPrincipal(Principal escenarioPrincipal) {
        this.escenarioPrincipal = escenarioPrincipal;
    }
    public void menuPrincipal(){
        escenarioPrincipal.menuPrincipal();
    } 
}
