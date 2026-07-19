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
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javax.swing.JOptionPane;
import org.antonytun.bean.Veterinario;
import org.antonytun.db.Conexion;
import org.antonytun.system.Principal;


public class VeterinarioController implements Initializable{
    private Principal escenarioPrincipal;
    private enum operaciones{GUARDAR, ELIMINAR, ACTUALIZAR, NINGUNO}
    private operaciones tipoDeOperacion = operaciones.NINGUNO;
    private DatePicker fecha;
    private ObservableList <Veterinario> listaVeterinario;
    @FXML private GridPane grpFechaIngreso;
    @FXML private TextField txtCodigoVeterinario;
    @FXML private TextField txtCorreoVeterinario;
    @FXML private TextField txtApellidoVeterinario;
    @FXML private TextField txtNombreVeterinario;
    @FXML private TextField txtTelefonoVeterinario;
    @FXML private TextField txtEspecialidad;
    @FXML private TextField txtEstado;
    @FXML private Button btnNuevo;
    @FXML private Button btnEliminar;
    @FXML private Button btnEditar;
    @FXML private Button btnReporte;
    @FXML private ImageView imgNuevo;
    @FXML private ImageView imgEditar;
    @FXML private ImageView imgEliminar;
    @FXML private ImageView imgReporte;
    @FXML private TableColumn colCodigoVeterinario;
    @FXML private TableColumn colNombreVeterinario;
    @FXML private TableColumn colApellidoVeterinario;
    @FXML private TableColumn colTelefonoVeterinario;
    @FXML private TableColumn colEspecialidad;
    @FXML private TableColumn colCorreoVeterinario;
    @FXML private TableColumn colFechaIngreso;
    @FXML private TableColumn colEstado;
    @FXML private TableView tblVeterinarios;
     
    @Override
    public void initialize(URL url, ResourceBundle rb) {
       fecha = new DatePicker (Locale.ENGLISH);
       fecha.setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
       fecha.getCalendarView().todayButtonTextProperty().set("Today");
       fecha.getCalendarView().setShowWeeks(false);
       fecha.getStylesheets().add("/org/antonytun/resource/LaPatitaFelizCSS.css");
       grpFechaIngreso.add(fecha, 5, 0);
       txtTelefonoVeterinario.setTextFormatter(new TextFormatter<String>(change -> {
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
        tblVeterinarios.setItems(getVeterinario());
        colCodigoVeterinario.setCellValueFactory(new PropertyValueFactory<Veterinario,Integer>("codigoVeterinario"));
        colNombreVeterinario.setCellValueFactory(new PropertyValueFactory<Veterinario,String>("nombreVeterinario"));
        colApellidoVeterinario.setCellValueFactory(new PropertyValueFactory<Veterinario,String>("apellidoVeterinario"));
        colEspecialidad.setCellValueFactory(new PropertyValueFactory<Veterinario,String>("especialidad"));
        colTelefonoVeterinario.setCellValueFactory(new PropertyValueFactory<Veterinario,String>("telefonoVeterinario"));
        colCorreoVeterinario.setCellValueFactory(new PropertyValueFactory<Veterinario,String>("correoVeterinario"));
        colFechaIngreso.setCellValueFactory(new PropertyValueFactory<Veterinario,Date>("fechaIngreso"));
        colEstado.setCellValueFactory(new PropertyValueFactory<Veterinario,String>("estado"));
    }
    public void seleccionarElemento(){
         if (tblVeterinarios.getSelectionModel() != null && tblVeterinarios.getSelectionModel().getSelectedItem() != null) {
        Veterinario veterinarioSeleccionado = (Veterinario) tblVeterinarios.getSelectionModel().getSelectedItem();
        txtCodigoVeterinario.setText(String.valueOf(((Veterinario)tblVeterinarios.getSelectionModel().getSelectedItem()).getCodigoVeterinario()));
        txtNombreVeterinario.setText(((Veterinario)tblVeterinarios.getSelectionModel().getSelectedItem()).getNombreVeterinario());
        txtApellidoVeterinario.setText(((Veterinario)tblVeterinarios.getSelectionModel().getSelectedItem()).getApellidoVeterinario());
        txtTelefonoVeterinario.setText(((Veterinario)tblVeterinarios.getSelectionModel().getSelectedItem()).getTelefonoVeterinario());
        txtEstado.setText(((Veterinario)tblVeterinarios.getSelectionModel().getSelectedItem()).getEstado());
        txtCorreoVeterinario.setText(((Veterinario)tblVeterinarios.getSelectionModel().getSelectedItem()).getCorreoVeterinario());
        fecha.selectedDateProperty().set(((Veterinario)tblVeterinarios.getSelectionModel().getSelectedItem()).getFechaIngreso());
        txtEspecialidad.setText(((Veterinario)tblVeterinarios.getSelectionModel().getSelectedItem()).getEspecialidad());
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
                tblVeterinarios.setDisable(true);
                tipoDeOperacion = operaciones.GUARDAR; 
                break;
            case GUARDAR:
                guardar();
                limpiarControles();
                desactivarControles();
                btnNuevo.setText("GUARDADR");
                btnEliminar.setText("CANCELAR");
                btnEditar.setDisable(false);
                btnReporte.setDisable(false);
                imgNuevo.setImage(new Image("/org/antonytun/image/ImagenAgregar.png"));
                imgEliminar.setImage(new Image ("/org/antonytun/image/ImagenEliminar.png"));
                tblVeterinarios.setDisable(false);
                tipoDeOperacion = operaciones.NINGUNO;
                cargarDatos();
                break;
        }
    }
    
    public void guardar(){
        if(txtNombreVeterinario.getText().isEmpty() || 
            txtApellidoVeterinario.getText().isEmpty() || 
            txtEspecialidad.getText().isEmpty() || 
            txtTelefonoVeterinario.getText().isEmpty() ||
            txtCorreoVeterinario.getText().isEmpty() ||
            fecha.getSelectedDate() == null ||
            txtEstado.getText().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Ingrese La Información Completa", "Campos Vacios", JOptionPane.ERROR_MESSAGE);
                return;
        }
        Veterinario registro = new Veterinario();
        registro.setNombreVeterinario(txtNombreVeterinario.getText());
        registro.setApellidoVeterinario(txtApellidoVeterinario.getText());
        registro.setEspecialidad(txtEspecialidad.getText());
        registro.setTelefonoVeterinario(txtTelefonoVeterinario.getText());
        registro.setCorreoVeterinario(txtCorreoVeterinario.getText());
        registro.setFechaIngreso(fecha.getSelectedDate());
        registro.setEstado(txtEstado.getText());
        try{
            java.sql.PreparedStatement procedimiento = Conexion.getInstance().getConexion().prepareCall("{call sp_AgregarVeterinario (?, ?, ?, ?, ?, ?,?)}");
            procedimiento.setString(1, registro.getNombreVeterinario());
            procedimiento.setString(2, registro.getApellidoVeterinario());
            procedimiento.setString(3, registro.getEspecialidad());
            procedimiento.setString(4, registro.getTelefonoVeterinario());
            procedimiento.setString(5, registro.getCorreoVeterinario());
            procedimiento.setDate(6, new java.sql.Date(registro.getFechaIngreso().getTime()));
            procedimiento.setString(7, registro.getEstado());
            procedimiento.execute();
            cargarDatos();
            listaVeterinario.add(registro);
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
                if(tblVeterinarios.getSelectionModel().getSelectedItem() != null){
                    int respuesta = JOptionPane.showConfirmDialog(null,"¿Está seguro de eliminar el registro?", "Eliminar Veterinario", JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE);
                    if (respuesta == JOptionPane.YES_OPTION){
                        try{
                            java.sql.PreparedStatement procedimiento = Conexion.getInstance().getConexion().prepareCall("{call sp_EliminarVeterinario (?)}");
                            procedimiento.setInt(1, (((Veterinario)tblVeterinarios.getSelectionModel().getSelectedItem()).getCodigoVeterinario()));
                            procedimiento.execute();
                            listaVeterinario.remove(tblVeterinarios.getSelectionModel().getSelectedIndex());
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
                if(tblVeterinarios.getSelectionModel().getSelectedItem() != null){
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
    
    public void actualizar (){
        try{
            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EditarVeterinario (?,?,?,?,?,?,?,?)}");
            Veterinario registro = (Veterinario) tblVeterinarios.getSelectionModel().getSelectedItem();
            registro.setNombreVeterinario(txtNombreVeterinario.getText());
            registro.setApellidoVeterinario(txtApellidoVeterinario.getText());
            registro.setEspecialidad(txtEspecialidad.getText());
            registro.setTelefonoVeterinario(txtTelefonoVeterinario.getText());
            registro.setCorreoVeterinario(txtCorreoVeterinario.getText());
            registro.setFechaIngreso(fecha.getSelectedDate());
            registro.setEstado(txtEstado.getText());
            procedimiento.setInt(1, registro.getCodigoVeterinario());
            procedimiento.setString(2, registro.getNombreVeterinario());
            procedimiento.setString(3, registro.getApellidoVeterinario());
            procedimiento.setString(4, registro.getEspecialidad());
            procedimiento.setString(5, registro.getTelefonoVeterinario());
            procedimiento.setString(6, registro.getCorreoVeterinario());
            procedimiento.setDate(7, new java.sql.Date(registro.getFechaIngreso().getTime()));
            procedimiento.setString(8, registro.getEstado());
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
    
    public ObservableList<Veterinario> getVeterinario(){
        ArrayList<Veterinario> lista = new ArrayList<Veterinario>();
        try{
           java.sql.PreparedStatement procedimiento = Conexion.getInstance().getConexion().prepareCall("call sp_ListarVeterinarios");
           ResultSet resultado = procedimiento.executeQuery();
           while(resultado.next()){
               lista.add(new Veterinario(resultado.getInt("codigoVeterinario"),
               resultado.getString("nombreVeterinario"),
               resultado.getString("apellidoVeterinario"),
               resultado.getString("especialidad"),
               resultado.getString("telefonoVeterinario"),
               resultado.getString("correoVeterinario"),
               resultado.getDate("fechaIngreso"),
               resultado.getString("estado")));
           }
        }catch(Exception e){
            e.printStackTrace();
        }
        return listaVeterinario = FXCollections.observableArrayList(lista);
    }
     public void desactivarControles(){
        txtCodigoVeterinario.setEditable(false);
        txtNombreVeterinario.setEditable(false);
        txtApellidoVeterinario.setEditable(false);
        txtEspecialidad.setEditable(false);
        txtTelefonoVeterinario.setEditable(false);
        txtCorreoVeterinario.setEditable(false);
        txtEstado.setEditable(false);
    }
    
    public void activarControles(){
        txtCodigoVeterinario.setEditable(false);
        txtNombreVeterinario.setEditable(true);
        txtApellidoVeterinario.setEditable(true);
        txtEspecialidad.setEditable(true);
        txtTelefonoVeterinario.setEditable(true);
        txtCorreoVeterinario.setEditable(true);
        txtEstado.setEditable(true);
    }
    public void limpiarControles(){
        txtCodigoVeterinario.clear();
        txtNombreVeterinario.clear();
        txtApellidoVeterinario.clear();
        txtEspecialidad.clear();
        txtTelefonoVeterinario.clear();
        txtCorreoVeterinario.clear();
        txtEstado.clear();
    }
    public Principal getEscenarioPrincipal(){
        return escenarioPrincipal;
    }
    public void setEscenarioPrincipal (Principal escenarioPrincipal){
        this.escenarioPrincipal = escenarioPrincipal;
    }
    public void menuPrincipal(){
        escenarioPrincipal.menuPrincipal();
    } 
}
