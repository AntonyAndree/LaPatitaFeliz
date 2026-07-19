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
import org.antonytun.bean.Mascota;
import org.antonytun.bean.Vacuna;
import org.antonytun.bean.Vacunacion;
import org.antonytun.bean.Veterinario;
import org.antonytun.db.Conexion;
import org.antonytun.system.Principal;


public class VacunacionController implements Initializable {
    private Principal escenarioPrincipal;
    private DatePicker fecha;
    private ObservableList <Vacunacion> listaVacunacion;
    private ObservableList <Veterinario> listaVeterinario;
    private ObservableList <Mascota> listaMascotas;
    private ObservableList <Vacuna> listaVacuna;
    private enum operaciones{GUARDAR, ELIMINAR, ACTUALIZAR, NINGUNO}
    private operaciones tipoDeOperacion = operaciones.NINGUNO;
    @FXML private GridPane grpFechaAplicacion;
    @FXML private TextField txtCodigoVacunacion;
    @FXML private TextField txtObservaciones;
    @FXML private Button btnNuevo;
    @FXML private Button btnEliminar;
    @FXML private Button btnEditar;
    @FXML private Button btnReporte;
    @FXML private ComboBox cmbCodigoVacuna;
    @FXML private ComboBox cmbCodigoMascota;
    @FXML private ComboBox cmbCodigoVeterinario;
    @FXML private ImageView imgNuevo;
    @FXML private ImageView imgEditar;
    @FXML private ImageView imgEliminar;
    @FXML private ImageView imgReporte;
    @FXML private TableColumn colCodigoVacunacion;
    @FXML private TableColumn colObservaciones;
    @FXML private TableColumn colFechaAplicacion;
    @FXML private TableColumn colCodigoMascota;
    @FXML private TableColumn colCodigoVeterinario;    
    @FXML private TableColumn colCodigoVacuna;  
    @FXML private TableView tblVacunaciones;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        fecha = new DatePicker(Locale.ENGLISH);
        fecha.setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        fecha.getCalendarView().todayButtonTextProperty().set("Today");
        fecha.getCalendarView().setShowWeeks(false);
        fecha.getStylesheets().add("/org/antonytun/resource/LaPatitaFelizCSS.css");
        grpFechaAplicacion.add(fecha, 1, 4);
        cmbCodigoMascota.setItems(getMascota());
        cmbCodigoVeterinario.setItems(getVeterinario());
        cmbCodigoVacuna.setItems(getVacuna());
        
        cargarDatos();
    }
    
    public void cargarDatos(){
        tblVacunaciones.setItems(getVacunacion());
        colCodigoVacunacion.setCellValueFactory(new PropertyValueFactory<Vacunacion,Integer>("codigoVacunacion"));
        colFechaAplicacion.setCellValueFactory(new PropertyValueFactory<Vacunacion,Date>("fechaAplicacion"));
        colObservaciones.setCellValueFactory(new PropertyValueFactory<Vacunacion,String>("observaciones"));
        colCodigoMascota.setCellValueFactory(new PropertyValueFactory<Vacunacion,Integer>("codigoMascota"));
        colCodigoVacuna.setCellValueFactory(new PropertyValueFactory<Vacunacion,Integer>("codigoVacuna"));
        colCodigoVeterinario.setCellValueFactory(new PropertyValueFactory<Vacunacion,Integer>("codigoVeterinario"));
    }
    public void seleccionarElemento(){
        if (tblVacunaciones.getSelectionModel() != null && tblVacunaciones.getSelectionModel().getSelectedItem() != null) {
        Vacunacion vacunacionSeleccionado = (Vacunacion) tblVacunaciones.getSelectionModel().getSelectedItem();
        txtCodigoVacunacion.setText(String.valueOf(((Vacunacion)tblVacunaciones.getSelectionModel().getSelectedItem()).getCodigoVacunacion()));
        cmbCodigoMascota.getSelectionModel().select(buscarMascota(((Vacunacion)tblVacunaciones.getSelectionModel().getSelectedItem()).getCodigoMascota()));
        cmbCodigoVeterinario.getSelectionModel().select(buscarVeterinario(((Vacunacion)tblVacunaciones.getSelectionModel().getSelectedItem()).getCodigoVeterinario()));
        cmbCodigoVacuna.getSelectionModel().select(buscarVacuna(vacunacionSeleccionado.getCodigoVacuna()));
        txtObservaciones.setText(((Vacunacion)tblVacunaciones.getSelectionModel().getSelectedItem()).getObservaciones());
        fecha.selectedDateProperty().set(((Vacunacion)tblVacunaciones.getSelectionModel().getSelectedItem()).getFechaAplicacion());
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
                tblVacunaciones.setDisable(true);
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
                tblVacunaciones.setDisable(false);
                tipoDeOperacion = operaciones.NINGUNO;
                cargarDatos();
                break;
        }
    }
    
    public void guardar(){
        if(txtObservaciones.getText().isEmpty() || 
            cmbCodigoVacuna.getSelectionModel().getSelectedItem() == null ||
            cmbCodigoMascota.getSelectionModel().getSelectedItem() == null ||
            cmbCodigoVeterinario.getSelectionModel().getSelectedItem() == null ||
            fecha.getSelectedDate() == null ) {
                JOptionPane.showMessageDialog(null, "Ingrese La Información Completa", "Campos Vacios", JOptionPane.ERROR_MESSAGE);
                return;
        }
        Vacunacion registro = new Vacunacion();
        registro.setObservaciones(txtObservaciones.getText());
        registro.setFechaAplicacion(fecha.getSelectedDate());
        Vacuna vacunaSeleccionado = (Vacuna) cmbCodigoVacuna.getSelectionModel().getSelectedItem();
        registro.setCodigoVacuna(vacunaSeleccionado.getCodigoVacuna());
        Mascota mascotaSeleccionado = (Mascota) cmbCodigoMascota.getSelectionModel().getSelectedItem();
        registro.setCodigoMascota(mascotaSeleccionado.getCodigoMascota());
        Veterinario veterinarioSeleccionado = (Veterinario) cmbCodigoVeterinario.getSelectionModel().getSelectedItem();
        registro.setCodigoVeterinario(veterinarioSeleccionado.getCodigoVeterinario());
        try{
            PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_AgregarVacunacion(?, ?, ?, ?, ?)}");
            procedimiento.setDate(1, new java.sql.Date(registro.getFechaAplicacion().getTime()));
            procedimiento.setString(2, registro.getObservaciones());
            procedimiento.setInt(3, registro.getCodigoMascota());
            procedimiento.setInt(4, registro.getCodigoVacuna());
            procedimiento.setInt(5, registro.getCodigoVeterinario());
            procedimiento.execute();
            listaVacunacion.add(registro);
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
                if(tblVacunaciones.getSelectionModel().getSelectedItem() != null){
                    int respuesta = JOptionPane.showConfirmDialog(null,"¿Está seguro de eliminar el registro?", "Eliminar Vacunacion", JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE);
                    if (respuesta == JOptionPane.YES_OPTION){
                        try{
                            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EliminarVacunacion(?)}");
                            procedimiento.setInt(1, (((Vacunacion)tblVacunaciones.getSelectionModel().getSelectedItem()).getCodigoVacunacion()));
                            procedimiento.execute();
                            listaVacunacion.remove(tblVacunaciones.getSelectionModel().getSelectedIndex());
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
                if(tblVacunaciones.getSelectionModel().getSelectedItem() != null){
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
            PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EditarVacunacion(?,?,?,?,?,?)}");
            Vacunacion registro = (Vacunacion) tblVacunaciones.getSelectionModel().getSelectedItem();
            registro.setObservaciones(txtObservaciones.getText());
            registro.setFechaAplicacion(fecha.getSelectedDate());
            procedimiento.setInt(1, registro.getCodigoVacunacion());
            procedimiento.setDate(2, new java.sql.Date(registro.getFechaAplicacion().getTime()));
            procedimiento.setString(3, registro.getObservaciones());
            procedimiento.setInt(4, registro.getCodigoMascota());
            procedimiento.setInt(5, registro.getCodigoVacuna()); 
            procedimiento.setInt(6, registro.getCodigoVeterinario());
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
                tipoDeOperacion = VacunacionController.operaciones.NINGUNO;
                break;
        }
    }
     public Mascota buscarMascota(int codigoMascota) {
    Mascota resultado = null;
    try {
        java.sql.PreparedStatement procedimiento =(java.sql.PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_BuscarMascota(?)}");
        procedimiento.setInt(1, codigoMascota);
        ResultSet registro = procedimiento.executeQuery();

        while (registro.next()) {
            resultado = new Mascota(
                registro.getInt("codigoMascota"),
                registro.getString("nombreMascota"),
                registro.getString("especie"),
                registro.getString("raza"),
                registro.getString("sexo"),
                registro.getDate("fechaNacimiento"),
                registro.getString("color"),
               (int) registro.getFloat("pesoActualKg"),
                registro.getInt("codigoCliente")
            );
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return resultado;
}
    
    public Veterinario buscarVeterinario(int codigoVeterinario) {
    Veterinario resultado = null;
    try {
        java.sql.PreparedStatement procedimiento = (java.sql.PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_BuscarVeterinario(?)}");
        procedimiento.setInt(1, codigoVeterinario);
        ResultSet registro = procedimiento.executeQuery();

        while (registro.next()) {
            resultado = new Veterinario(
                registro.getInt("codigoVeterinario"),
                registro.getString("nombreVeterinario"),
                registro.getString("apellidoVeterinario"),
                registro.getString("especialidad"),
                registro.getString("telefonoVeterinario"),
                registro.getString("correoVeterinario"),
                registro.getDate("fechaIngreso"),
                registro.getString("estado")
            );
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return resultado;
}
    public Vacuna buscarVacuna(int codigoVacuna) {
    Vacuna resultado = null;
    try {
        java.sql.PreparedStatement procedimiento = (java.sql.PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_BuscarVacuna(?)}");
        procedimiento.setInt(1, codigoVacuna);
        ResultSet registro = procedimiento.executeQuery();

        while (registro.next()) {
            resultado = new Vacuna(
                registro.getInt("codigoVacuna"),
                registro.getString("nombreVacuna"),
                registro.getString("descripcion"),
                registro.getString("dosis"),
                registro.getInt("frecuenciaMeses"));
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return resultado;
}
    public ObservableList<Mascota> getMascota(){
        ArrayList<Mascota> lista = new ArrayList<Mascota>();
        try{
            java.sql.PreparedStatement procedimiento =(java.sql.PreparedStatement) Conexion.getInstance().getConexion().prepareCall("{call sp_ListarMascotas}");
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
        return listaMascotas = FXCollections.observableArrayList(lista);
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
    public ObservableList<Vacunacion> getVacunacion(){
        ArrayList<Vacunacion> lista = new ArrayList<Vacunacion>();
        try{
            PreparedStatement procedimiento =(PreparedStatement) Conexion.getInstance().getConexion().prepareCall("{call sp_ListarVacunaciones}");
            ResultSet resultado = procedimiento.executeQuery();
            while(resultado.next()){
                lista.add(new Vacunacion(resultado.getInt("codigoVacunacion"),
                               resultado.getDate("fechaAplicacion"),
                               resultado.getString("observaciones"),
                               resultado.getInt("codigoMascota"),
                               resultado.getInt("codigoVacuna"),
                               resultado.getInt("codigoVeterinario")));
            }     
        }catch(Exception e){
            e.printStackTrace();
        } 
        return listaVacunacion= FXCollections.observableArrayList(lista);
    }
    public ObservableList<Vacuna> getVacuna(){
        ArrayList<Vacuna> lista = new ArrayList<Vacuna>();
        try{
            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_ListarVacunas}");
            ResultSet resultado = procedimiento.executeQuery();
            while(resultado.next()){
                lista.add(new Vacuna(resultado.getInt("codigovacuna"),
                               resultado.getString("nombreVacuna"),
                               resultado.getString("dosis"),
                               resultado.getString("descripcion"),
                               resultado.getInt("frecuenciaMeses")));
            }     
        }catch(Exception e){
            e.printStackTrace();
        } 
        return listaVacuna = FXCollections.observableArrayList(lista);
    }
    public void desactivarControles(){
        txtCodigoVacunacion.setEditable(false);
        txtObservaciones.setEditable(false);
        cmbCodigoMascota.setEditable(false);
        cmbCodigoVeterinario.setEditable(false);
        cmbCodigoVacuna.setEditable(false);
    }
    
    public void activarControles(){
        txtCodigoVacunacion.setEditable(false);
        txtObservaciones.setEditable(true);
        cmbCodigoVeterinario.setEditable(false);
        cmbCodigoMascota.setEditable(false);
        cmbCodigoVacuna.setEditable(false);
    }
    
    public void limpiarControles(){
        txtCodigoVacunacion.clear();
        txtObservaciones.clear();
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
