package org.antonytun.controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
//import javafx.scene.control.MenuItem;
import org.antonytun.system.Principal;


public class MenuPrincipalController implements Initializable {
    private Principal escenarioPrincipal;
     @FXML 
     private Button botonPro;
     private Button btnCliente;
     private Button btnNuevo;
     private Button btnEliminar;
     private Button btnEditar;
     private Button btnReporte;
     
     private TableColumn colCodigoCliente;
     private TableColumn colNombreCliente;
     private TableColumn colApellidoCliente;
     private TableColumn colTelefonoCliente;
     private TableColumn colDireccionCliente;
     private TableColumn colCorreoCliente;
     private TableColumn colFechaRegistro;
     
     
    @FXML
     
    private void handleButtonAction(ActionEvent event) {
    if (event.getSource() == botonPro) {
        escenarioPrincipal.MenuProgra();
    } 
}

    @Override
    public void initialize(URL url, ResourceBundle rb) {
       
    }

    public Principal getEscenarioPrincipal() {
        return escenarioPrincipal;
    }

    public void setEscenarioPrincipal(Principal escenarioPrincipal) {
        this.escenarioPrincipal = escenarioPrincipal;
    }
  
    public void ventanaClientes(){
        escenarioPrincipal.ventanaClientes();
    }
    public void ventanaVeterinarios (){
        escenarioPrincipal.ventanaVeterinarios();
    }
    public void ventanaProveedores(){
        escenarioPrincipal.ventanaProveedores();
    }
    public void ventanaVacunas(){
        escenarioPrincipal.ventanaVacunas();
    }
    public void ventanaEmpleados(){
        escenarioPrincipal.ventanaEmpleados();
    }
    public void ventanaMascotas(){
        escenarioPrincipal.ventanaMascotas();
    }
    public void ventanaConsultas(){
        escenarioPrincipal.ventanaConsultas();
    }
    public void ventanaModulos(){
        escenarioPrincipal.ventanaModulos();
    }
}
