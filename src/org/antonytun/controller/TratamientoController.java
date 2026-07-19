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
import org.antonytun.bean.Consulta;
import org.antonytun.bean.Tratamiento;
import org.antonytun.db.Conexion;
import org.antonytun.system.Principal;


public class TratamientoController implements Initializable {
    private Principal escenarioPrincipal;
    private DatePicker fecha;
    private ObservableList <Tratamiento> listaTratamientos;
    private ObservableList <Consulta> listaConsultas;
    private enum operaciones{GUARDAR, ELIMINAR, ACTUALIZAR, NINGUNO}
    private operaciones tipoDeOperacion = operaciones.NINGUNO;
    @FXML private GridPane grpFechaInicio;
    @FXML private TextField txtCodigoTratamiento;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtMedicamentosIndicados;
    @FXML private Button btnNuevo;
    @FXML private Button btnEliminar;
    @FXML private Button btnEditar;
    @FXML private Button btnReporte;
    @FXML private ComboBox cmbCodigoConsultas;
    @FXML private ImageView imgNuevo;
    @FXML private ImageView imgEditar;
    @FXML private ImageView imgEliminar;
    @FXML private ImageView imgReporte;
    @FXML private TableColumn colCodigoTratamiento;
    @FXML private TableColumn colDescripcion;
    @FXML private TableColumn colFechaInicio;
    @FXML private TableColumn colFechaFin;
    @FXML private TableColumn colMedicamentos;
    @FXML private TableColumn colCodigoConsul;
    @FXML private TableColumn colCodigoVeterinario;    
    @FXML private TableView tblTratamientos;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        fecha = new DatePicker(Locale.ENGLISH);
        fecha.setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        fecha.getCalendarView().todayButtonTextProperty().set("Today");
        fecha.getCalendarView().setShowWeeks(false);
        fecha.getStylesheets().add("/org/antonytun/resource/LaPatitaFelizCSS.css");
        grpFechaInicio.add(fecha, 1, 3);
        fecha = new DatePicker(Locale.ENGLISH);
        fecha.setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        fecha.getCalendarView().todayButtonTextProperty().set("Today");
        fecha.getCalendarView().setShowWeeks(false);
        fecha.getStylesheets().add("/org/antonytun/resource/LaPatitaFelizCSS.css");
        grpFechaInicio.add(fecha, 4, 3);
        cmbCodigoConsultas.setItems(getConsulta());
        cargarDatos();
    }
    public void cargarDatos(){
        tblTratamientos.setItems(getTratamiento());
        colCodigoTratamiento.setCellValueFactory(new PropertyValueFactory<Tratamiento,Integer>("codigoTratamiento"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<Tratamiento,String>("descripcion"));
        colFechaInicio.setCellValueFactory(new PropertyValueFactory<Tratamiento,Date>("fechaInicio"));
        colFechaFin.setCellValueFactory(new PropertyValueFactory<Tratamiento,String>("fechaFin"));
        colMedicamentos.setCellValueFactory(new PropertyValueFactory<Tratamiento,String>("medicamentosIndicados"));
        colCodigoConsul.setCellValueFactory(new PropertyValueFactory<Tratamiento,Integer>("codigoConsulta"));
    }
    
    public void seleccionarElemento(){
        if (tblTratamientos.getSelectionModel() != null && tblTratamientos.getSelectionModel().getSelectedItem() != null) {
        Tratamiento tratamientoSeleccionado = (Tratamiento) tblTratamientos.getSelectionModel().getSelectedItem();
        txtCodigoTratamiento.setText(String.valueOf(((Tratamiento)tblTratamientos.getSelectionModel().getSelectedItem()).getCodigoTratamiento()));
        cmbCodigoConsultas.getSelectionModel().select(buscarConsulta(((Tratamiento)tblTratamientos.getSelectionModel().getSelectedItem()).getCodigoConsulta()));
        txtDescripcion.setText(((Tratamiento)tblTratamientos.getSelectionModel().getSelectedItem()).getDescripcion());
        txtMedicamentosIndicados.setText(((Tratamiento)tblTratamientos.getSelectionModel().getSelectedItem()).getMedicamentosIndicados());
        fecha.selectedDateProperty().set(((Tratamiento)tblTratamientos.getSelectionModel().getSelectedItem()).getFechaFin());
        fecha.selectedDateProperty().set(((Tratamiento)tblTratamientos.getSelectionModel().getSelectedItem()).getFechaInicio());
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
                tblTratamientos.setDisable(true);
                tipoDeOperacion = TratamientoController.operaciones.GUARDAR; 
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
                tblTratamientos.setDisable(false);
                tipoDeOperacion = TratamientoController.operaciones.NINGUNO;
                cargarDatos();
                break;
        }
    }
    
    public void guardar(){
        if(txtDescripcion.getText().isEmpty() || 
            txtMedicamentosIndicados.getText().isEmpty() || 
            cmbCodigoConsultas.getSelectionModel().getSelectedItem() == null ||
            fecha.getSelectedDate() == null){
                JOptionPane.showMessageDialog(null, "Ingrese La Información Completa", "Campos Vacios", JOptionPane.ERROR_MESSAGE);
                return;
        }
        
        Tratamiento registro = new Tratamiento();
        registro.setDescripcion(txtDescripcion.getText());
        registro.setMedicamentosIndicados(txtMedicamentosIndicados.getText());
        registro.setFechaInicio(fecha.getSelectedDate());
        registro.setFechaFin(fecha.getSelectedDate());
        Consulta consultaSeleccionado = (Consulta) cmbCodigoConsultas.getSelectionModel().getSelectedItem();
        try{
            PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_AgregarTratamiento(?, ?, ?, ?, ?)}");
            procedimiento.setString(1, registro.getDescripcion());
            procedimiento.setDate(2, new java.sql.Date(registro.getFechaInicio().getTime()));
            procedimiento.setDate(3, new java.sql.Date(registro.getFechaFin().getTime()));
            procedimiento.setString(4, registro.getMedicamentosIndicados());
            procedimiento.setInt(5, consultaSeleccionado.getCodigoConsulta());
            procedimiento.execute();
            listaTratamientos.add(registro);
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
                if(tblTratamientos.getSelectionModel().getSelectedItem() != null){
                    int respuesta = JOptionPane.showConfirmDialog(null,"¿Está seguro de eliminar el registro?", "Eliminar Consulta", JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE);
                    if (respuesta == JOptionPane.YES_OPTION){
                        try{
                            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EliminarConsulta(?)}");
                            procedimiento.setInt(1, (((Tratamiento)tblTratamientos.getSelectionModel().getSelectedItem()).getCodigoConsulta()));
                            procedimiento.execute();
                            listaConsultas.remove(tblTratamientos.getSelectionModel().getSelectedIndex());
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
                if(tblTratamientos.getSelectionModel().getSelectedItem() != null){
                    btnNuevo.setDisable(true);
                    btnEliminar.setDisable(true);
                    btnEditar.setText("ACTUALIZAR");
                    btnReporte.setText("CANCELAR");
                    imgEditar.setImage(new Image("/org/antonytun/image/ImagenActualizar.png"));
                    imgReporte.setImage(new Image("/org/antonytun/image/ImagenCancelar.png"));
                    activarControles();
                    tipoDeOperacion = TratamientoController.operaciones.ACTUALIZAR;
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
                tipoDeOperacion = TratamientoController.operaciones.NINGUNO;
                
                break;   
        }
    }
    
    public void actualizar(){
        try{
            PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EditarTratamiento(?,?,?,?,?,?)}");
            Tratamiento registro = (Tratamiento) tblTratamientos.getSelectionModel().getSelectedItem();
            registro.setDescripcion(txtDescripcion.getText());
            registro.setFechaInicio(fecha.getSelectedDate());
            registro.setFechaFin(fecha.getSelectedDate());
            registro.setMedicamentosIndicados(txtMedicamentosIndicados.getText());
            procedimiento.setInt(1, registro.getCodigoTratamiento());
            procedimiento.setString(2, registro.getDescripcion());
            procedimiento.setDate(3, new java.sql.Date(registro.getFechaInicio().getTime()));
            procedimiento.setDate(4, new java.sql.Date(registro.getFechaFin().getTime()));
            procedimiento.setString(5, registro.getMedicamentosIndicados());
            procedimiento.setInt(6, registro.getCodigoConsulta()); 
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
                tipoDeOperacion = TratamientoController.operaciones.NINGUNO;
                break;
        }
    }
    public Consulta buscarConsulta(int codigoConsulta) {
    Consulta resultado = null;
    try {
        PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_BuscarConsulta(?)}");
        procedimiento.setInt(1, codigoConsulta);
        ResultSet registro = procedimiento.executeQuery();

        while (registro.next()) {
            resultado = new Consulta(
                registro.getInt("codigoConsulta"),
                registro.getDate("fechaConsulta"),
                registro.getString("motivo"),
                registro.getString("diagnostico"),
                registro.getString("observaciones"),
                registro.getInt("codigoMascota"),
                registro.getInt("codigoVeterinario")
            );
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return resultado;
}
     public ObservableList<Consulta> getConsulta(){
        ArrayList<Consulta> lista = new ArrayList<Consulta>();
        try{
            java.sql.PreparedStatement procedimiento =(java.sql.PreparedStatement) Conexion.getInstance().getConexion().prepareCall("{call sp_ListarConsultas}");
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
    
    public ObservableList<Tratamiento> getTratamiento(){
        ArrayList<Tratamiento> lista = new ArrayList<Tratamiento>();
        try{
            PreparedStatement procedimiento =(PreparedStatement) Conexion.getInstance().getConexion().prepareCall("{call sp_ListarTratamiento}");
            ResultSet resultado = procedimiento.executeQuery();
            while(resultado.next()){
                lista.add(new Tratamiento(resultado.getInt("codigoTratamiento"),
                               resultado.getString("descripcion"),
                               resultado.getDate("fechaInicio"),
                               resultado.getDate("fechaFin"),
                               resultado.getString("medicamentosIndicados"),
                               resultado.getInt("codigoConsulta")));
            }     
        }catch(Exception e){
            e.printStackTrace();
        } 
        return listaTratamientos= FXCollections.observableArrayList(lista);
    }
    
     public void desactivarControles(){
        txtCodigoTratamiento.setEditable(false);
        txtDescripcion.setEditable(false);
        txtMedicamentosIndicados.setEditable(false);
        cmbCodigoConsultas.setEditable(false);
    }
    
    public void activarControles(){
        txtCodigoTratamiento.setEditable(false);
        txtDescripcion.setEditable(true);
        txtMedicamentosIndicados.setEditable(true);
        cmbCodigoConsultas.setEditable(false);
    }
    
    public void limpiarControles(){
        txtCodigoTratamiento.clear();
        txtDescripcion.clear();
        txtMedicamentosIndicados.clear();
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
