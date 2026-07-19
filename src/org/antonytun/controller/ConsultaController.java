package org.antonytun.controller;

import java.sql.PreparedStatement;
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
import org.antonytun.bean.Consulta;
import org.antonytun.bean.Mascota;
import org.antonytun.bean.Veterinario;
import org.antonytun.db.Conexion;
import org.antonytun.system.Principal;

public class ConsultaController implements Initializable {
    private Principal escenarioPrincipal;
    private DatePicker fecha;
    private ObservableList <Consulta> listaConsultas;
    private ObservableList <Mascota> listaMascotas;
    private ObservableList <Veterinario> listaVeterinario;
    private enum operaciones{GUARDAR, ELIMINAR, ACTUALIZAR, NINGUNO}
    private operaciones tipoDeOperacion = operaciones.NINGUNO;
    @FXML private GridPane grpFechaConsulta;
    @FXML private TextField txtMotivo;
    @FXML private TextField txtObservaciones;
    @FXML private TextField txtDiagnostico;
    @FXML private TextField txtCodigoConsulta;
    @FXML private Button btnNuevo;
    @FXML private Button btnEliminar;
    @FXML private Button btnEditar;
    @FXML private Button btnReporte;
    @FXML private TextField txtSexo;
    @FXML private ComboBox cmbCodigoMascota;
    @FXML private ComboBox cmbCodigoVeterinario;
    @FXML private ImageView imgNuevo;
    @FXML private ImageView imgEditar;
    @FXML private ImageView imgEliminar;
    @FXML private ImageView imgReporte;
    @FXML private TableColumn colFechaConsulta;
    @FXML private TableColumn colMotivo;
    @FXML private TableColumn colCodigoConsulta;
    @FXML private TableColumn colDiagnostico;
    @FXML private TableColumn colObservaciones;
    @FXML private TableColumn colCodigoMascota;
    @FXML private TableColumn colCodigoVeterinario;
    @FXML private TableView tblConsultas;
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        fecha = new DatePicker(Locale.ENGLISH);
        fecha.setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        fecha.getCalendarView().todayButtonTextProperty().set("Today");
        fecha.getCalendarView().setShowWeeks(false);
        fecha.getStylesheets().add("/org/antonytun/resource/LaPatitaFelizCSS.css");
        cmbCodigoMascota.setItems(getMascota());
        cmbCodigoVeterinario.setItems(getVeterinario());
        grpFechaConsulta.add(fecha, 3, 4);
        cargarDatos();
    }
    public void cargarDatos(){
        tblConsultas.setItems(getConsulta());
        colCodigoConsulta.setCellValueFactory(new PropertyValueFactory<Consulta,Integer>("codigoConsulta"));
        colFechaConsulta.setCellValueFactory(new PropertyValueFactory<Consulta,Date>("fechaConsulta"));
        colMotivo.setCellValueFactory(new PropertyValueFactory<Consulta,String>("motivo"));
        colDiagnostico.setCellValueFactory(new PropertyValueFactory<Consulta,String>("diagnostico"));
        colObservaciones.setCellValueFactory(new PropertyValueFactory<Consulta,String>("observaciones"));
        colCodigoMascota.setCellValueFactory(new PropertyValueFactory<Consulta,Integer>("codigoMascota"));
        colCodigoVeterinario.setCellValueFactory(new PropertyValueFactory<Consulta,Integer>("codigoVeterinario"));
    }
     public void seleccionarElemento(){
        if (tblConsultas.getSelectionModel() != null && tblConsultas.getSelectionModel().getSelectedItem() != null) {
        Consulta mascotaSeleccionado = (Consulta) tblConsultas.getSelectionModel().getSelectedItem();
        txtCodigoConsulta.setText(String.valueOf(((Consulta)tblConsultas.getSelectionModel().getSelectedItem()).getCodigoConsulta()));
        cmbCodigoMascota.getSelectionModel().select(buscarMascota(((Consulta)tblConsultas.getSelectionModel().getSelectedItem()).getCodigoMascota()));
        cmbCodigoVeterinario.getSelectionModel().select(buscarVeterinario(((Consulta)tblConsultas.getSelectionModel().getSelectedItem()).getCodigoVeterinario()));
        txtMotivo.setText(((Consulta)tblConsultas.getSelectionModel().getSelectedItem()).getMotivo());
        txtDiagnostico.setText(((Consulta)tblConsultas.getSelectionModel().getSelectedItem()).getDiagnostico());
        txtObservaciones.setText(((Consulta)tblConsultas.getSelectionModel().getSelectedItem()).getObservaciones());
        fecha.selectedDateProperty().set(((Consulta)tblConsultas.getSelectionModel().getSelectedItem()).getFechaConsulta());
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
                tblConsultas.setDisable(true);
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
                tblConsultas.setDisable(false);
                tipoDeOperacion = operaciones.NINGUNO;
                cargarDatos();
                break;
        }
    }
        public void guardar(){
        if(txtMotivo.getText().isEmpty() || 
            txtDiagnostico.getText().isEmpty() || 
            txtObservaciones.getText().isEmpty() ||
            cmbCodigoMascota.getSelectionModel().getSelectedItem() == null ||
            cmbCodigoVeterinario.getSelectionModel().getSelectedItem() == null ||
            fecha.getSelectedDate() == null){
                JOptionPane.showMessageDialog(null, "Ingrese La Información Completa", "Campos Vacios", JOptionPane.ERROR_MESSAGE);
                return;
        }
        
        Consulta registro = new Consulta();
        registro.setMotivo(txtMotivo.getText());
        registro.setDiagnostico(txtDiagnostico.getText());
        registro.setObservaciones(txtObservaciones.getText());
        registro.setFechaConsulta(fecha.getSelectedDate());
        Mascota mascotaSeleccionado = (Mascota) cmbCodigoMascota.getSelectionModel().getSelectedItem();
        registro.setCodigoMascota(mascotaSeleccionado.getCodigoMascota());
        Veterinario veterinarioSeleccionado = (Veterinario) cmbCodigoVeterinario.getSelectionModel().getSelectedItem();
        registro.setCodigoVeterinario(veterinarioSeleccionado.getCodigoVeterinario());
        try{
            PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_AgregarConsulta(?, ?, ?, ?, ?, ?)}");
            procedimiento.setDate(1, new java.sql.Date(registro.getFechaConsulta().getTime()));
            procedimiento.setString(2, registro.getMotivo());
            procedimiento.setString(3, registro.getDiagnostico());
            procedimiento.setString(4, registro.getObservaciones());
            procedimiento.setInt(5, registro.getCodigoMascota());
            procedimiento.setInt(6, registro.getCodigoVeterinario());
            procedimiento.execute();
            listaConsultas.add(registro);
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
                if(tblConsultas.getSelectionModel().getSelectedItem() != null){
                    int respuesta = JOptionPane.showConfirmDialog(null,"¿Está seguro de eliminar el registro?", "Eliminar Consulta", JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE);
                    if (respuesta == JOptionPane.YES_OPTION){
                        try{
                            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EliminarConsulta(?)}");
                            procedimiento.setInt(1, (((Consulta)tblConsultas.getSelectionModel().getSelectedItem()).getCodigoConsulta()));
                            procedimiento.execute();
                            listaConsultas.remove(tblConsultas.getSelectionModel().getSelectedIndex());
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
                if(tblConsultas.getSelectionModel().getSelectedItem() != null){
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
            PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EditarConsulta(?,?,?,?,?,?,?)}");
            Consulta registro = (Consulta) tblConsultas.getSelectionModel().getSelectedItem();
            registro.setMotivo(txtMotivo.getText());
            registro.setDiagnostico(txtDiagnostico.getText());
            registro.setObservaciones(txtObservaciones.getText());
            registro.setFechaConsulta(fecha.getSelectedDate());
            procedimiento.setInt(1, registro.getCodigoConsulta());
            procedimiento.setDate(2, new java.sql.Date(registro.getFechaConsulta().getTime()));
            procedimiento.setString(3, registro.getMotivo());
            procedimiento.setString(4, registro.getDiagnostico());
            procedimiento.setString(5, registro.getObservaciones());
            procedimiento.setInt(6, registro.getCodigoMascota()); 
            procedimiento.setInt(7, registro.getCodigoVeterinario());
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
                tipoDeOperacion = ConsultaController.operaciones.NINGUNO;
                break;
        }
    }
     public ObservableList<Consulta> getConsulta(){
        ArrayList<Consulta> lista = new ArrayList<Consulta>();
        try{
            PreparedStatement procedimiento =(PreparedStatement) Conexion.getInstance().getConexion().prepareCall("{call sp_ListarConsultas}");
            ResultSet resultado = procedimiento.executeQuery();
            while(resultado.next()){
                lista.add(new Consulta(resultado.getInt("codigoConsulta"),
                               resultado.getDate("fechaConsulta"),
                               resultado.getString("motivo"),
                               resultado.getString("diagnostico"),
                               resultado.getString("observaciones"),
                               resultado.getInt("codigoMascota"),
                               resultado.getInt("codigoVeterinario")));
            }     
        }catch(Exception e){
            e.printStackTrace();
        } 
        return listaConsultas= FXCollections.observableArrayList(lista);
    }
   public Mascota buscarMascota(int codigoMascota) {
    Mascota resultado = null;
    try {
        PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_BuscarMascota(?)}");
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
        PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_BuscarVeterinario(?)}");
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
        public void desactivarControles(){
        txtCodigoConsulta.setEditable(false);
        txtMotivo.setEditable(false);
        txtDiagnostico.setEditable(false);
        txtObservaciones.setEditable(false);
        cmbCodigoVeterinario.setEditable(false);
        cmbCodigoMascota.setEditable(false);
    }
    
    public void activarControles(){
        txtCodigoConsulta.setEditable(false);
        txtMotivo.setEditable(true);
        txtDiagnostico.setEditable(true);
        txtObservaciones.setEditable(true);
        cmbCodigoVeterinario.setEditable(false);
        cmbCodigoMascota.setEditable(false);
    }
    
    public void limpiarControles(){
        txtCodigoConsulta.clear();
        txtMotivo.clear();
        txtDiagnostico.clear();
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
