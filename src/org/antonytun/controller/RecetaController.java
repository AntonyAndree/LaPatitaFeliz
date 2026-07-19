package org.antonytun.controller;

import com.mysql.jdbc.PreparedStatement;
import java.net.URL;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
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
import org.antonytun.bean.Medicamento;
import org.antonytun.bean.Receta;
import org.antonytun.db.Conexion;
import org.antonytun.report.GenerarReporte;
import org.antonytun.system.Principal;


public class RecetaController implements Initializable {
    private Principal escenarioPrincipal;
    private enum operaciones{GUARDAR, ELIMINAR, ACTUALIZAR, NINGUNO}
    private operaciones tipoDeOperacion = operaciones.NINGUNO;
    private ObservableList <Receta> listaRecetas;
    private ObservableList <Medicamento> listaMedicamento;
    private ObservableList <Consulta> listaConsultas;
    @FXML private GridPane grpRecetas;
    @FXML private TextField txtCodigoReceta;
    @FXML private TextField txtDosis;
    @FXML private TextField txtFrecuencia;
    @FXML private TextField txtIndicaciones;
    @FXML private TextField txtDuracionDias;
    @FXML private Button btnNuevo;
    @FXML private Button btnEliminar;
    @FXML private Button btnEditar;
    @FXML private Button btnReporte;
    @FXML private ComboBox cmbCodigoConsultas;
    @FXML private ComboBox cmbCodigoMedicamentos;
    @FXML private ImageView imgNuevo;
    @FXML private ImageView imgEditar;
    @FXML private ImageView imgEliminar;
    @FXML private ImageView imgReporte;
    @FXML private TableColumn colCodigoReceta;
    @FXML private TableColumn colFrecuencia;
    @FXML private TableColumn colDuracionDias;
    @FXML private TableColumn colIndicaciones;
    @FXML private TableColumn colCodigoConsulta;
    @FXML private TableColumn colCodigoMedicamento;    
    @FXML private TableColumn colDosis;  
    @FXML private TableView tblRecetas;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cargarDatos();
        cmbCodigoConsultas.setItems(getConsulta());
        cmbCodigoMedicamentos.setItems(getMedicamento());
    }
    
    public void cargarDatos(){
        tblRecetas.setItems(getReceta());
        colCodigoReceta.setCellValueFactory(new PropertyValueFactory<Receta,Integer>("codigoReceta"));
        colDosis.setCellValueFactory(new PropertyValueFactory<Receta,String>("dosis"));
        colFrecuencia.setCellValueFactory(new PropertyValueFactory<Receta,String>("frecuencia"));
        colDuracionDias.setCellValueFactory(new PropertyValueFactory<Receta,Integer>("duracionDias"));
        colIndicaciones.setCellValueFactory(new PropertyValueFactory<Receta,String>("indicaciones"));
        colCodigoConsulta.setCellValueFactory(new PropertyValueFactory<Receta,Integer>("codigoConsulta"));
        colCodigoMedicamento.setCellValueFactory(new PropertyValueFactory<Receta,Integer>("codigoMedicamento"));
    }
    public void seleccionarElemento(){
        if (tblRecetas.getSelectionModel() != null && tblRecetas.getSelectionModel().getSelectedItem() != null) {
        Receta recetaSeleccionado = (Receta) tblRecetas.getSelectionModel().getSelectedItem();
        txtCodigoReceta.setText(String.valueOf(((Receta)tblRecetas.getSelectionModel().getSelectedItem()).getCodigoReceta()));
        cmbCodigoConsultas.getSelectionModel().select(buscarConsulta(((Receta)tblRecetas.getSelectionModel().getSelectedItem()).getCodigoConsulta()));
        cmbCodigoMedicamentos.getSelectionModel().select(buscarMedicamento(((Receta)tblRecetas.getSelectionModel().getSelectedItem()).getCodigoMedicamento()));
        txtDosis.setText(((Receta)tblRecetas.getSelectionModel().getSelectedItem()).getDosis());
        txtFrecuencia.setText(((Receta)tblRecetas.getSelectionModel().getSelectedItem()).getFrecuencia());
        txtIndicaciones.setText(((Receta)tblRecetas.getSelectionModel().getSelectedItem()).getIndicaciones());
        txtDuracionDias.setText(String.valueOf(((Receta)tblRecetas.getSelectionModel().getSelectedItem()).getDuracionDias()));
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
                tblRecetas.setDisable(true);
                tipoDeOperacion = RecetaController.operaciones.GUARDAR; 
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
                tblRecetas.setDisable(false);
                tipoDeOperacion = RecetaController.operaciones.NINGUNO;
                cargarDatos();
                break;
        }
    }
    
    public void guardar(){
        Receta registro = new Receta();
        if(txtDosis.getText().isEmpty() || 
            txtFrecuencia.getText().isEmpty() || 
            txtIndicaciones.getText().isEmpty() |
            cmbCodigoConsultas.getSelectionModel().getSelectedItem() == null ||
            cmbCodigoMedicamentos.getSelectionModel().getSelectedItem() == null ||
            txtDuracionDias.getText().isEmpty()){
                JOptionPane.showMessageDialog(null, "Ingrese La Información Completa", "Campos Vacios", JOptionPane.ERROR_MESSAGE);
                return;
        }
        try {
            registro.setDuracionDias(Integer.parseInt(txtDuracionDias.getText()));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Días debe ser un número entero.");
            return;
        }
        registro.setDosis(txtDosis.getText());
        registro.setFrecuencia(txtFrecuencia.getText());
        registro.setDuracionDias(Integer.parseInt(txtDuracionDias.getText()));
        registro.setIndicaciones((txtIndicaciones.getText()));
        Medicamento medicamentoSeleccionado = (Medicamento) cmbCodigoMedicamentos.getSelectionModel().getSelectedItem();
        Consulta consultaSeleccionado = (Consulta) cmbCodigoConsultas.getSelectionModel().getSelectedItem();
        try{
            PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_AgregarReceta(?, ?, ?, ?, ?,?)}");
            procedimiento.setString(1, registro.getDosis());
            procedimiento.setString(2, registro.getFrecuencia());
            procedimiento.setInt(3, registro.getDuracionDias());
            procedimiento.setString(4, registro.getIndicaciones());
            procedimiento.setInt(5, consultaSeleccionado.getCodigoConsulta());
            procedimiento.setInt(6, medicamentoSeleccionado.getCodigoMedicamento());
            procedimiento.execute();
            listaRecetas.add(registro);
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
                if(tblRecetas.getSelectionModel().getSelectedItem() != null){
                    int respuesta = JOptionPane.showConfirmDialog(null,"¿Está seguro de eliminar el registro?", "Eliminar Receta", JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE);
                    if (respuesta == JOptionPane.YES_OPTION){
                        try{
                            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EliminarReceta(?)}");
                            procedimiento.setInt(1, (((Receta)tblRecetas.getSelectionModel().getSelectedItem()).getCodigoReceta()));
                            procedimiento.execute();
                            listaRecetas.remove(tblRecetas.getSelectionModel().getSelectedIndex());
                            limpiarControles();
                        }catch(Exception e){
                            e.printStackTrace();
                        }
                    }
                }else{
                    JOptionPane.showMessageDialog(null, "Debe Seleccionar un elemento");
                }
        }
    }public void editar (){
        switch (tipoDeOperacion){
            case NINGUNO:
                if(tblRecetas.getSelectionModel().getSelectedItem() != null){
                    btnNuevo.setDisable(true);
                    btnEliminar.setDisable(true);
                    btnEditar.setText("ACTUALIZAR");
                    btnReporte.setText("CANCELAR");
                    imgEditar.setImage(new Image("/org/antonytun/image/ImagenActualizar.png"));
                    imgReporte.setImage(new Image("/org/antonytun/image/ImagenCancelar.png"));
                    activarControles();
                    tipoDeOperacion = RecetaController.operaciones.ACTUALIZAR;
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
                tipoDeOperacion = RecetaController.operaciones.NINGUNO;
                
                break;   
        }
    }
    public void actualizar(){
        
        try{
            try {
            int duracion;
                duracion = Integer.parseInt(txtDuracionDias.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Días debe ser un número entero.");
            return;
        }
            PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EditarReceta(?,?,?,?,?,?,?)}");
            Receta registro = (Receta) tblRecetas.getSelectionModel().getSelectedItem();
            registro.setDosis(txtDosis.getText());
            registro.setFrecuencia(txtFrecuencia.getText());
            registro.setDuracionDias(Integer.parseInt(txtDuracionDias.getText()));
            registro.setIndicaciones(txtIndicaciones.getText());
            procedimiento.setInt(1, registro.getCodigoReceta());
            procedimiento.setString(2, registro.getDosis());
            procedimiento.setString(3, registro.getFrecuencia());        
            procedimiento.setInt(4, registro.getDuracionDias());         
            procedimiento.setString(5, registro.getIndicaciones());
            procedimiento.setInt(6, registro.getCodigoConsulta());
            procedimiento.setInt(7, registro.getCodigoMedicamento());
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
                tipoDeOperacion = RecetaController.operaciones.NINGUNO;
                break;
        }
    }
     public void imprimirReporte(){
        Map parametros = new HashMap();
        parametros.put("codigoReceta", null);
        GenerarReporte.mostrarReporte("ReporteRecetas.jasper", "Reporte de Recetas", parametros);
    }
    public Medicamento buscarMedicamento(int codigoMedicamento) {
    Medicamento resultado = null;
    try {
        PreparedStatement procedimiento =(PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_BuscarMedicamento(?)}");
        procedimiento.setInt(1, codigoMedicamento);
        ResultSet registro = procedimiento.executeQuery();

        while (registro.next()) {
            resultado = new Medicamento(
                registro.getInt("codigoMedicamento"),
                registro.getString("nombreMedicamento"),
                registro.getString("descripcion"),
                registro.getInt("stock"),
                registro.getFloat("precioUnitario"),
                registro.getDate("fechaVencimiento"),   
                registro.getInt("codigoProveedor")
            );
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return resultado;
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
    public ObservableList<Receta> getReceta(){
        ArrayList<Receta> lista = new ArrayList<Receta>();
        try{
            PreparedStatement procedimiento =(PreparedStatement) Conexion.getInstance().getConexion().prepareCall("{call sp_ListarRecetas}");
            ResultSet resultado = procedimiento.executeQuery();
            while(resultado.next()){
                lista.add(new Receta(resultado.getInt("codigoReceta"),
                               resultado.getString("dosis"),
                               resultado.getString("frecuencia"),
                               resultado.getInt("duracionDias"),
                               resultado.getString("indicaciones"),
                               resultado.getInt("codigoConsulta"),
                               resultado.getInt("codigoMedicamento")));
            }     
        }catch(Exception e){
            e.printStackTrace();
        } 
        return listaRecetas= FXCollections.observableArrayList(lista);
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
    
    public void desactivarControles(){
        txtCodigoReceta.setEditable(false);
        txtDosis.setEditable(false);
        txtFrecuencia.setEditable(false);
        txtDuracionDias.setEditable(false);
        txtIndicaciones.setEditable(false);
        cmbCodigoConsultas.setEditable(false);
        cmbCodigoMedicamentos.setEditable(false);
    }
    
    public void activarControles(){
        txtCodigoReceta.setEditable(false);
        txtDosis.setEditable(true);
        txtFrecuencia.setEditable(true);
        txtDuracionDias.setEditable(true);
        txtIndicaciones.setEditable(true);
        cmbCodigoConsultas.setEditable(false);
        cmbCodigoMedicamentos.setEditable(false);
    }
    
    public void limpiarControles(){
        txtCodigoReceta.clear();
        txtDosis.clear();
        txtFrecuencia.clear();
        txtDuracionDias.clear();
        txtIndicaciones.clear();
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
