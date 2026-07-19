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
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javax.swing.JOptionPane;
import org.antonytun.bean.Cita;
import org.antonytun.bean.Consulta;
import org.antonytun.bean.Mascota;
import org.antonytun.bean.Veterinario;
import org.antonytun.db.Conexion;
import org.antonytun.system.Principal;


public class CitaController implements Initializable{
    private Principal escenarioPrincipal;
    private DatePicker fecha;
    private ObservableList <Cita> listaCitas;
    private ObservableList <Veterinario> listaVeterinario;
    private ObservableList <Mascota> listaMascotas;
    private Spinner hora;
    private Spinner<Integer> hourSpinner;
    private Spinner<Integer> minuteSpinner;
    private enum operaciones{GUARDAR, ELIMINAR, ACTUALIZAR, NINGUNO}
    private operaciones tipoDeOperacion = operaciones.NINGUNO;
    @FXML private GridPane grpFechaCita;
    @FXML private TextField txtCodigoCita;
    @FXML private TextField txtMotivo;
    @FXML private Button btnNuevo;
    @FXML private Button btnEliminar;
    @FXML private Button btnEditar;
    @FXML private Button btnReporte;
    @FXML private ComboBox cmbCodigoMascota;
    @FXML private ComboBox cmbCodigoVeterinario;
    @FXML private ComboBox cmbEstado;
    @FXML private ImageView imgNuevo;
    @FXML private ImageView imgEditar;
    @FXML private ImageView imgEliminar;
    @FXML private ImageView imgReporte;
    @FXML private TableColumn colCodigoCita;
    @FXML private TableColumn colEstado;
    @FXML private TableColumn colFechaCita;
    @FXML private TableColumn colMotivo;
    @FXML private TableColumn colCodigoMascota;
    @FXML private TableColumn colCodigoVeterinario;    
    @FXML private TableView tblCitas;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        fecha = new DatePicker(Locale.ENGLISH);
        fecha.setDateFormat(new SimpleDateFormat("yyyy-MM-dd"));
        fecha.getCalendarView().todayButtonTextProperty().set("Today");
        fecha.getCalendarView().setShowWeeks(false);
        fecha.getStylesheets().add("/org/antonytun/resource/LaPatitaFelizCSS.css");
        grpFechaCita.add(fecha, 1, 4);
        hourSpinner = new Spinner<>(0, 23, 12);
        minuteSpinner = new Spinner<>(0, 59, 0);
        hourSpinner.setEditable(false);
        minuteSpinner.setEditable(false);
        HBox horaBox = new HBox(6);
        horaBox.getChildren().addAll(hourSpinner, minuteSpinner);
        hourSpinner.setPrefWidth(80);
        minuteSpinner.setPrefWidth(80);
        grpFechaCita.add(horaBox, 3, 4);
        cmbCodigoMascota.setItems(getMascota());
        cmbCodigoVeterinario.setItems(getVeterinario());
        cmbEstado.getItems().addAll("Pendiente", "Completada", "Cancelada");
        cargarDatos();
    }
    
    public void cargarDatos(){
        tblCitas.setItems(getCita());
        colCodigoCita.setCellValueFactory(new PropertyValueFactory<Cita,Integer>("codigoCita"));
        colFechaCita.setCellValueFactory(new PropertyValueFactory<Cita,Date>("fechaCita"));
        colMotivo.setCellValueFactory(new PropertyValueFactory<Cita,String>("motivo"));
        colEstado.setCellValueFactory(new PropertyValueFactory<Cita,String>("estado"));
        colCodigoMascota.setCellValueFactory(new PropertyValueFactory<Cita,Integer>("codigoMascota"));
        colCodigoVeterinario.setCellValueFactory(new PropertyValueFactory<Cita,Integer>("codigoVeterinario"));
    }
    public void seleccionarElemento(){
        if (tblCitas.getSelectionModel() != null && tblCitas.getSelectionModel().getSelectedItem() != null) {
        Cita citaSeleccionada = (Cita) tblCitas.getSelectionModel().getSelectedItem();
        txtCodigoCita.setText(String.valueOf(((Cita)tblCitas.getSelectionModel().getSelectedItem()).getCodigoCita()));
        cmbCodigoMascota.getSelectionModel().select(buscarMascota(((Cita)tblCitas.getSelectionModel().getSelectedItem()).getCodigoMascota()));
        cmbCodigoVeterinario.getSelectionModel().select(buscarVeterinario(((Cita)tblCitas.getSelectionModel().getSelectedItem()).getCodigoVeterinario()));
        txtMotivo.setText(((Cita)tblCitas.getSelectionModel().getSelectedItem()).getMotivo());
        cmbEstado.getSelectionModel().select(citaSeleccionada.getEstado());
        fecha.selectedDateProperty().set(((Cita)tblCitas.getSelectionModel().getSelectedItem()).getFechaCita());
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
                tblCitas.setDisable(true);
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
                tblCitas.setDisable(false);
                tipoDeOperacion = operaciones.NINGUNO;
                cargarDatos();
                break;
        }
    }
    
    public void guardar(){
        if(txtMotivo.getText().isEmpty() || 
            cmbEstado.getSelectionModel().getSelectedItem() == null ||
            cmbCodigoMascota.getSelectionModel().getSelectedItem() == null ||
            cmbCodigoVeterinario.getSelectionModel().getSelectedItem() == null ||
            fecha.getSelectedDate() == null ) {
                JOptionPane.showMessageDialog(null, "Ingrese La Información Completa", "Campos Vacios", JOptionPane.ERROR_MESSAGE);
                return;
        }
        Cita registro = new Cita();
        registro.setMotivo(txtMotivo.getText());
        registro.setFechaCita(fecha.getSelectedDate());
        registro.setEstado(cmbEstado.getSelectionModel().getSelectedItem().toString());
        Mascota mascotaSeleccionado = (Mascota) cmbCodigoMascota.getSelectionModel().getSelectedItem();
        registro.setCodigoMascota(mascotaSeleccionado.getCodigoMascota());
        Veterinario veterinarioSeleccionado = (Veterinario) cmbCodigoVeterinario.getSelectionModel().getSelectedItem();
        registro.setCodigoVeterinario(veterinarioSeleccionado.getCodigoVeterinario());
        try{
            PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_AgregarCita(?, ?, ?, ?, ?)}");
            procedimiento.setDate(1, new java.sql.Date(registro.getFechaCita().getTime()));
            procedimiento.setString(2, registro.getMotivo());
            procedimiento.setString(3, registro.getEstado());
            procedimiento.setInt(4, registro.getCodigoMascota());
            procedimiento.setInt(5, registro.getCodigoVeterinario());
            procedimiento.execute();
            listaCitas.add(registro);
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
                if(tblCitas.getSelectionModel().getSelectedItem() != null){
                    int respuesta = JOptionPane.showConfirmDialog(null,"¿Está seguro de eliminar el registro?", "Eliminar Cita", JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE);
                    if (respuesta == JOptionPane.YES_OPTION){
                        try{
                            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EliminarCita(?)}");
                            procedimiento.setInt(1, (((Cita)tblCitas.getSelectionModel().getSelectedItem()).getCodigoCita()));
                            procedimiento.execute();
                            listaCitas.remove(tblCitas.getSelectionModel().getSelectedIndex());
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
                if(tblCitas.getSelectionModel().getSelectedItem() != null){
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
            PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EditarCita(?,?,?,?,?,?)}");
            Cita registro = (Cita) tblCitas.getSelectionModel().getSelectedItem();
            registro.setMotivo(txtMotivo.getText());
            registro.setEstado((String) cmbEstado.getSelectionModel().getSelectedItem());
            registro.setFechaCita(fecha.getSelectedDate());
            procedimiento.setInt(1, registro.getCodigoCita());
            procedimiento.setDate(2, new java.sql.Date(registro.getFechaCita().getTime()));
            procedimiento.setString(3, registro.getMotivo());
            procedimiento.setString(4, registro.getEstado());
            procedimiento.setInt(5, registro.getCodigoMascota()); 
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
                tipoDeOperacion = CitaController.operaciones.NINGUNO;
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
    
    public ObservableList<Cita> getCita(){
        ArrayList<Cita> lista = new ArrayList<Cita>();
        try{
            PreparedStatement procedimiento =(PreparedStatement) Conexion.getInstance().getConexion().prepareCall("{call sp_ListarCitas}");
            ResultSet resultado = procedimiento.executeQuery();
            while(resultado.next()){
                lista.add(new Cita(resultado.getInt("codigoCita"),
                               resultado.getDate("fechaCita"),
                               resultado.getString("motivo"),
                               resultado.getString("estado"),
                               resultado.getInt("codigoMascota"),
                               resultado.getInt("codigoVeterinario")));
            }     
        }catch(Exception e){
            e.printStackTrace();
        } 
        return listaCitas= FXCollections.observableArrayList(lista);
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
    public void desactivarControles(){
        txtCodigoCita.setEditable(false);
        txtMotivo.setEditable(false);
        cmbEstado.setEditable(false);
        cmbCodigoVeterinario.setEditable(false);
        cmbCodigoMascota.setEditable(false);
    }
    
    public void activarControles(){
        txtCodigoCita.setEditable(false);
        txtMotivo.setEditable(true);
        cmbEstado.setEditable(true);
        cmbCodigoVeterinario.setEditable(false);
        cmbCodigoMascota.setEditable(false);
    }
    
    public void limpiarControles(){
        txtCodigoCita.clear();
        txtMotivo.clear();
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
