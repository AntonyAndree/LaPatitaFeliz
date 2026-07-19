package org.antonytun.controller;

import com.mysql.jdbc.PreparedStatement;
import java.net.URL;
import java.sql.ResultSet;
import java.util.ArrayList;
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
import org.antonytun.bean.Proveedor;
import org.antonytun.db.Conexion;
import org.antonytun.system.Principal;


public class ProveedorController implements Initializable {
    private Principal escenarioPrincipal;
    private enum operaciones{GUARDAR, ELIMINAR, ACTUALIZAR, NINGUNO}
    private operaciones tipoDeOperacion = operaciones.NINGUNO;
    private ObservableList <Proveedor> listaProveedor;
    @FXML private GridPane grpProveedores;
    @FXML private TextField txtCorreoProveedor;
    @FXML private TextField txtCodigoProveedor;
    @FXML private TextField txtApellidoProveedor;
    @FXML private TextField txtNombreProveedor;
    @FXML private TextField txtTelefonoProveedor;
    @FXML private Button btnNuevo;
    @FXML private Button btnEliminar;
    @FXML private Button btnEditar;
    @FXML private Button btnReporte;
    @FXML private ImageView imgNuevo;
    @FXML private ImageView imgEditar;
    @FXML private ImageView imgEliminar;
    @FXML private ImageView imgReporte;
    @FXML private TableColumn colCodigoProveedor;
    @FXML private TableColumn colNombreProveedor;
    @FXML private TableColumn colApellidoProveedor;
    @FXML private TableColumn colTelefonoProveedor;
    @FXML private TableColumn colCorreoProveedor;
    @FXML private TableView tblProveedores;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        txtTelefonoProveedor.setTextFormatter(new TextFormatter<String>(change -> {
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
        tblProveedores.setItems(getProveedor());
        colCodigoProveedor.setCellValueFactory(new PropertyValueFactory<Proveedor,Integer>("codigoProveedor"));
        colNombreProveedor.setCellValueFactory(new PropertyValueFactory<Proveedor,String>("nombreProveedor"));
        colApellidoProveedor.setCellValueFactory(new PropertyValueFactory<Proveedor,String>("apellidoProveedor"));
        colTelefonoProveedor.setCellValueFactory(new PropertyValueFactory<Proveedor,String>("telefonoProveedor"));
        colCorreoProveedor.setCellValueFactory(new PropertyValueFactory<Proveedor,String>("correoProveedor"));
    }
    public void seleccionarElemento(){
        if (tblProveedores.getSelectionModel() != null && tblProveedores.getSelectionModel().getSelectedItem() != null) {
        Proveedor proveedorSeleccionado = (Proveedor) tblProveedores.getSelectionModel().getSelectedItem();
        txtCodigoProveedor.setText(String.valueOf(((Proveedor)tblProveedores.getSelectionModel().getSelectedItem()).getCodigoProveedor()));
        txtNombreProveedor.setText(((Proveedor)tblProveedores.getSelectionModel().getSelectedItem()).getNombreProveedor());
        txtApellidoProveedor.setText(((Proveedor)tblProveedores.getSelectionModel().getSelectedItem()).getApellidoProveedor());
        txtTelefonoProveedor.setText(((Proveedor)tblProveedores.getSelectionModel().getSelectedItem()).getTelefonoProveedor());
        txtCorreoProveedor.setText(((Proveedor)tblProveedores.getSelectionModel().getSelectedItem()).getCorreoProveedor());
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
                tblProveedores.setDisable(true);
                tipoDeOperacion = operaciones.GUARDAR; 
                break;
            case GUARDAR:
                guardar();
                limpiarControles();
                desactivarControles();
                btnNuevo.setText("GUARDAR");
                btnEliminar.setText("ELIMINAR");
                btnEditar.setDisable(false);
                btnReporte.setDisable(false);
                imgNuevo.setImage(new Image("/org/antonytun/image/ImagenAgregar.png"));
                imgEliminar.setImage(new Image ("/org/antonytun/image/ImagenEliminar.png"));
                tblProveedores.setDisable(false);
                tipoDeOperacion = operaciones.NINGUNO;
                cargarDatos();
                break;
        }
    }
    
    public void guardar(){
        if(txtNombreProveedor.getText().isEmpty() || 
            txtApellidoProveedor.getText().isEmpty() || 
            txtTelefonoProveedor.getText().isEmpty() || 
            txtCorreoProveedor.getText().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Ingrese La Información Completa", "Campos Vacios", JOptionPane.ERROR_MESSAGE);
                return;
        }
        Proveedor registro = new Proveedor();
        registro.setNombreProveedor(txtNombreProveedor.getText());
        registro.setApellidoProveedor(txtApellidoProveedor.getText());
        registro.setTelefonoProveedor(txtTelefonoProveedor.getText());
        registro.setCorreoProveedor(txtCorreoProveedor.getText());
        try{
            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_AgregarProveedor(?,?,?,?)}");
            procedimiento.setString(1, registro.getNombreProveedor());
            procedimiento.setString(2, registro.getApellidoProveedor());
            procedimiento.setString(3, registro.getTelefonoProveedor());
            procedimiento.setString(4, registro.getCorreoProveedor());
            procedimiento.execute();
            listaProveedor.add(registro);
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
                if(tblProveedores.getSelectionModel().getSelectedItem() != null){
                    int respuesta = JOptionPane.showConfirmDialog(null,"¿Está seguro de eliminar el registro?", "Eliminar Proveedor", JOptionPane.YES_NO_OPTION,JOptionPane.QUESTION_MESSAGE);
                    if (respuesta == JOptionPane.YES_OPTION){
                        try{
                            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EliminarProveedor (?)}");
                            procedimiento.setInt(1, (((Proveedor)tblProveedores.getSelectionModel().getSelectedItem()).getCodigoProveedor()));
                            procedimiento.execute();
                            listaProveedor.remove(tblProveedores.getSelectionModel().getSelectedIndex());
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
                if(tblProveedores.getSelectionModel().getSelectedItem() != null){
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
            PreparedStatement procedimiento = (PreparedStatement)Conexion.getInstance().getConexion().prepareCall("{call sp_EditarProveedores(?,?,?,?,?)}");
            Proveedor registro = (Proveedor) tblProveedores.getSelectionModel().getSelectedItem();
            registro.setNombreProveedor(txtNombreProveedor.getText());
            registro.setApellidoProveedor(txtApellidoProveedor.getText());
            registro.setTelefonoProveedor(txtTelefonoProveedor.getText());
            registro.setCorreoProveedor(txtCorreoProveedor.getText());
            procedimiento.setInt(1, registro.getCodigoProveedor());
            procedimiento.setString(2, registro.getNombreProveedor());
            procedimiento.setString(3, registro.getApellidoProveedor());
            procedimiento.setString(4, registro.getTelefonoProveedor());
            procedimiento.setString(5, registro.getCorreoProveedor());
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
        txtCodigoProveedor.setEditable(false);
        txtNombreProveedor.setEditable(false);
        txtApellidoProveedor.setEditable(false);
        txtTelefonoProveedor.setEditable(false);
        txtCorreoProveedor.setEditable(false);
    }
    
    public void activarControles(){
        txtCodigoProveedor.setEditable(false);
        txtNombreProveedor.setEditable(true);
        txtApellidoProveedor.setEditable(true);
        txtTelefonoProveedor.setEditable(true);
        txtCorreoProveedor.setEditable(true);
    }
    
    public void limpiarControles(){
        txtCodigoProveedor.clear();
        txtNombreProveedor.clear();
        txtApellidoProveedor.clear();
        txtTelefonoProveedor.clear();
        txtCorreoProveedor.clear();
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
