package org.antonytun.controller;

import com.mysql.jdbc.PreparedStatement;
import java.sql.ResultSet;
import eu.schudt.javafx.controls.calendar.DatePicker;
import java.net.URL;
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
import org.antonytun.bean.Cliente;
import org.antonytun.bean.Mascota;
import org.antonytun.db.Conexion;
import org.antonytun.system.Principal;


public class MascotaController implements Initializable{
    private Principal escenarioPrincipal;
    private ObservableList <Mascota> listaMascota;
    private ObservableList <Cliente> listaCliente;
    private DatePicker fecha;
    private enum operaciones{GUARDAR, ELIMINAR, ACTUALIZAR, NINGUNO}
    private operaciones tipoDeOperacion = operaciones.NINGUNO;
    @FXML private GridPane grpFechaNacimiento;
    @FXML private TextField txtCodigoMascota;
    @FXML private TextField txtNombreMascota;
    @FXML private TextField txtColor;
    @FXML private TextField txtEspecie;
    @FXML private TextField txtRaza;
    @FXML private TextField txtPesoActualkg;
    @FXML private Button btnNuevo;
    @FXML private Button btnEliminar;
    @FXML private Button btnEditar;
    @FXML private Button btnReporte;
    @FXML private TextField txtSexo;
    @FXML private ComboBox cmbCodigoCliente;
    @FXML private ImageView imgNuevo;
    @FXML private ImageView imgEditar;
    @FXML private ImageView imgEliminar;
    @FXML private ImageView imgReporte;
    @FXML private TableColumn colCodigoMascota;
    @FXML private TableColumn colNombreMascota;
    @FXML private TableColumn colEspecie;
    @FXML private TableColumn colRaza;
    @FXML private TableColumn colSexo;
    @FXML private TableColumn colFechaNacimiento;
    @FXML private TableColumn colColor;
    @FXML private TableColumn colPesoActualkg;
    @FXML private TableColumn colCodCliente;
    @FXML private TableView tblMascotas;
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        fecha = new DatePicker(Locale.ENGLISH);
        fecha.setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        fecha.getCalendarView().todayButtonTextProperty().set("Today");
        fecha.getCalendarView().setShowWeeks(false);
        fecha.getStylesheets().add("/org/antonytun/resource/LaPatitaFelizCSS.css");
        grpFechaNacimiento.add(fecha, 1, 3);
        cmbCodigoCliente.setItems(getCliente());
        cargarDatos();
    }
    
    public void cargarDatos(){
        tblMascotas.setItems(getMascota());
        colCodigoMascota.setCellValueFactory(new PropertyValueFactory<Mascota,Integer>("codigoMascota"));
        colNombreMascota.setCellValueFactory(new PropertyValueFactory<Mascota,String>("nombreMascota"));
        colEspecie.setCellValueFactory(new PropertyValueFactory<Mascota,String>("especie"));
        colRaza.setCellValueFactory(new PropertyValueFactory<Mascota,String>("raza"));
        colSexo.setCellValueFactory(new PropertyValueFactory<Mascota,String>("sexo"));
        colFechaNacimiento.setCellValueFactory(new PropertyValueFactory<Mascota,Date>("fechaNacimiento"));
        colColor.setCellValueFactory(new PropertyValueFactory<Mascota,String>("color"));
        colPesoActualkg.setCellValueFactory(new PropertyValueFactory<Mascota,String>("pesoActualkg"));
        colCodCliente.setCellValueFactory(new PropertyValueFactory<Mascota,Integer>("codigoCliente"));
    }
    
    public void seleccionarElemento(){
        if (tblMascotas.getSelectionModel() != null && tblMascotas.getSelectionModel().getSelectedItem() != null) {
        Mascota mascotaSeleccionado = (Mascota) tblMascotas.getSelectionModel().getSelectedItem();
        txtCodigoMascota.setText(String.valueOf(((Mascota)tblMascotas.getSelectionModel().getSelectedItem()).getCodigoMascota()));
        cmbCodigoCliente.getSelectionModel().select(buscarCliente(((Mascota)tblMascotas.getSelectionModel().getSelectedItem()).getCodigoCliente()));
        txtNombreMascota.setText(((Mascota)tblMascotas.getSelectionModel().getSelectedItem()).getNombreMascota());
        txtColor.setText(((Mascota)tblMascotas.getSelectionModel().getSelectedItem()).getColor());
        txtSexo.setText(((Mascota)tblMascotas.getSelectionModel().getSelectedItem()).getSexo());
        txtEspecie.setText(((Mascota)tblMascotas.getSelectionModel().getSelectedItem()).getEspecie());
        txtRaza.setText(((Mascota)tblMascotas.getSelectionModel().getSelectedItem()).getRaza());
        txtPesoActualkg.setText(String.valueOf(((Mascota)tblMascotas.getSelectionModel().getSelectedItem()).getPesoActualkg()));
        fecha.selectedDateProperty().set(((Mascota)tblMascotas.getSelectionModel().getSelectedItem()).getFechaNacimiento());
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
                tblMascotas.setDisable(true);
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
                tblMascotas.setDisable(false);
                tipoDeOperacion = operaciones.NINGUNO;
                cargarDatos();
                break;
        }
    }
    
    public void guardar(){
        if(txtNombreMascota.getText().isEmpty() || 
            txtColor.getText().isEmpty() || 
            txtSexo.getText().isEmpty() || 
            txtEspecie.getText().isEmpty() || 
            txtRaza.getText().isEmpty() || 
            txtPesoActualkg.getText().isEmpty() ||
            fecha.getSelectedDate() == null){
                JOptionPane.showMessageDialog(null, "Ingrese La Información Completa", "Campos Vacios", JOptionPane.ERROR_MESSAGE);
                return;
        }
        Mascota registro = new Mascota();
        registro.setNombreMascota(txtNombreMascota.getText());
        registro.setColor(txtColor.getText());
        registro.setSexo(txtSexo.getText());
        registro.setEspecie(txtEspecie.getText());
        registro.setRaza(txtRaza.getText());
        registro.setPesoActualkg(Float.parseFloat(txtPesoActualkg.getText()));
        registro.setFechaNacimiento(fecha.getSelectedDate());
        Cliente clienteSeleccionado = (Cliente) cmbCodigoCliente.getSelectionModel().getSelectedItem();
        registro.setCodigoCliente(clienteSeleccionado.getCodigoCliente());
        try{
            PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_AgregarMascota(?, ?, ?, ?, ?, ?, ?, ?)}");
            procedimiento.setString(1, registro.getNombreMascota());
            procedimiento.setString(2, registro.getEspecie());
            procedimiento.setString(3, registro.getRaza());
            procedimiento.setString(4, registro.getSexo());
            procedimiento.setDate(5, new java.sql.Date(registro.getFechaNacimiento().getTime()));
            procedimiento.setString(6, registro.getColor());
            procedimiento.setFloat(7, registro.getPesoActualkg());
            procedimiento.setInt(8, registro.getCodigoCliente());
            procedimiento.execute();
            listaMascota.add(registro);
        }catch(Exception e){
            e.printStackTrace();
        }
    }
    
     public void eliminar(){
        switch(tipoDeOperacion){
            case GUARDAR:
                desactivarControles();
                limpiarControles();
                btnNuevo.setText("GUARDADR");
                btnEliminar.setText("CANCELAR");
                btnEditar.setDisable(false);
                btnReporte.setDisable(false);
                imgNuevo.setImage(new Image("/org/antonytun/image/ImagenGuardar.png"));
                imgEliminar.setImage(new Image ("/org/antonytun/image/ImagenCancelar.png"));
                tipoDeOperacion = operaciones.NINGUNO;
                break;
            default:
                if(tblMascotas.getSelectionModel().getSelectedItem() != null){
                    int respuesta = JOptionPane.showConfirmDialog(null,"¿Está seguro de eliminar el registro?", "Eliminar Mascota", JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE);
                    if (respuesta == JOptionPane.YES_OPTION){
                        try{
                            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EliminarMascota(?)}");
                            procedimiento.setInt(1, (((Mascota)tblMascotas.getSelectionModel().getSelectedItem()).getCodigoMascota()));
                            procedimiento.execute();
                            listaMascota.remove(tblMascotas.getSelectionModel().getSelectedIndex());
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
                if(tblMascotas.getSelectionModel().getSelectedItem() != null){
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
            PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EditarMascotas(?,?,?,?,?,?,?,?,?)}");
            Mascota registro = (Mascota) tblMascotas.getSelectionModel().getSelectedItem();
            registro.setNombreMascota(txtNombreMascota.getText());
            registro.setColor(txtColor.getText());
            registro.setSexo(txtSexo.getText());
            registro.setEspecie(txtEspecie.getText());
            registro.setRaza(txtRaza.getText());
            registro.setPesoActualkg(Float.parseFloat(txtPesoActualkg.getText()));
            registro.setFechaNacimiento(fecha.getSelectedDate());
            procedimiento.setInt(1, registro.getCodigoMascota());
            procedimiento.setString(2, registro.getNombreMascota());
            procedimiento.setString(3, registro.getEspecie());
            procedimiento.setString(4, registro.getRaza());
            procedimiento.setString(5, registro.getSexo());
            procedimiento.setDate(6, new java.sql.Date(registro.getFechaNacimiento().getTime()));
            procedimiento.setString(7, registro.getColor());
            procedimiento.setFloat(8, registro.getPesoActualkg()); 
            procedimiento.setInt(9, registro.getCodigoCliente());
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
                tipoDeOperacion = operaciones.NINGUNO;
                break;
        }
    }
    public ObservableList<Mascota> getMascota(){
        ArrayList<Mascota> lista = new ArrayList<Mascota>();
        try{
            PreparedStatement procedimiento =(PreparedStatement) Conexion.getInstance().getConexion().prepareCall("{call sp_ListarMascotas}");
            ResultSet resultado = procedimiento.executeQuery();
            while(resultado.next()){
                lista.add(new Mascota(resultado.getInt("codigoMascota"),
                               resultado.getString("nombreMascota"),
                               resultado.getString("especie"),
                               resultado.getString("raza"),
                               resultado.getString("sexo"),
                               resultado.getDate("fechaNacimiento"),
                               resultado.getString("color"),
                               resultado.getFloat("pesoActualkg"),               
                               resultado.getInt("codigoCliente")));
            }     
        }catch(Exception e){
            e.printStackTrace();
        } 
        return listaMascota = FXCollections.observableArrayList(lista);
    }
    public ObservableList<Cliente> getCliente(){
        ArrayList<Cliente> lista = new ArrayList<Cliente>();
        try{
            java.sql.PreparedStatement procedimiento = Conexion.getInstance().getConexion().prepareCall("{call sp_ListarClientes}");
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
    
    
    public void desactivarControles(){
        txtCodigoMascota.setEditable(false);
        txtNombreMascota.setEditable(false);
        txtColor.setEditable(false);
        txtRaza.setEditable(false);
        txtSexo.setEditable(false);
        txtEspecie.setEditable(false);
        txtPesoActualkg.setEditable(false);
        cmbCodigoCliente.setEditable(false);
    }
    
    public void activarControles(){
        txtCodigoMascota.setEditable(false);
        txtNombreMascota.setEditable(true);
        txtColor.setEditable(true);
        txtRaza.setEditable(true);
        txtSexo.setEditable(true);
        txtEspecie.setEditable(true);
        txtPesoActualkg.setEditable(true);
        cmbCodigoCliente.setEditable(false);
    }
    
    public void limpiarControles(){
        txtCodigoMascota.clear();
        txtNombreMascota.clear();
        txtColor.clear();
        txtRaza.clear();
        txtEspecie.clear();
        txtSexo.clear();
        txtPesoActualkg.clear();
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
