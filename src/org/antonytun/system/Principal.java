//Antony Andree Tun Garcia
//2021469
//IN5AM
//Fecha de Creacion 2 de Abril del 2025 - 
//Modificación: 22/04/2025 -
//Modificacion 2: 23/04/2025
//Modificacion 3: 4/05/2025
//Modificación 4: 5/05/2025
//Modificación 5: 6/05/2025
//Modificación 6: 12/05/2025
//Modificación 7: 13/05/2025
//Modificacion 8: 14/05/2025
//Modificación 9: 15/05/2025
//Modificación 10: 19/05/2025
//Modificació 11: 20/05/2025
//Modificación 12: 21/05/2025
//Modificación 13: 22/05/2025
//Modificación 14: 23/05/2025

package org.antonytun.system;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.fxml.Initializable;
import java.io.InputStream;
import javafx.fxml.JavaFXBuilderFactory;
import javafx.scene.layout.AnchorPane;
import org.antonytun.controller.CitaController;
import org.antonytun.controller.ClienteController;
import org.antonytun.controller.CompraController;
import org.antonytun.controller.ConsultaController;
import org.antonytun.controller.EmpleadoController;
import org.antonytun.controller.FacturaController;
import org.antonytun.controller.MascotaController;
import org.antonytun.controller.MedicamentoController;
import org.antonytun.controller.MenuPrincipalController;
import org.antonytun.controller.ModulosController;
import org.antonytun.controller.ProgramadorController;
import org.antonytun.controller.ProveedorController;
import org.antonytun.controller.RecetaController;
import org.antonytun.controller.TratamientoController;
import org.antonytun.controller.VacunaController;
import org.antonytun.controller.VacunacionController;
import org.antonytun.controller.VeterinarioController;

public class Principal extends Application {
    private final String PAQUETE_VISTA = "/org/antonytun/view/" ;
    private Stage escenarioPrincipal;
    private Scene escena;
   
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage escenarioPrincipal) throws Exception {
        this.escenarioPrincipal = escenarioPrincipal;
        escenarioPrincipal.getIcons().add(new Image("/org/antonytun/image/LogoPatitaFeliz.png"));
        escenarioPrincipal.setTitle("Antony Tun - Veterinaria La Patita Feliz");
        menuPrincipal();
        escenarioPrincipal.show();
    }  
    
    public void menuPrincipal(){
    try{
        MenuPrincipalController menu = (MenuPrincipalController) cambiarEscena("MenuPrincipalView.fxml", 727, 650); 
        menu.setEscenarioPrincipal(this);
    }catch(Exception e){
        e.printStackTrace();
    }
}
     public void MenuProgra(){
     try{
         ProgramadorController menuProgra = (ProgramadorController) cambiarEscena ("AboutView.fxml", 395, 600);
         menuProgra.setEscenarioPrincipal(this);
         }catch(Exception e){
        e.printStackTrace();
    }
}
     public void  ventanaClientes(){
         try{
             ClienteController vistaCliente = (ClienteController) cambiarEscena ("ClienteView.fxml", 1025, 560);
             vistaCliente.setEscenarioPrincipal(this);
         }catch (Exception e){
             e.printStackTrace();
         }
     }
     
     public void ventanaVeterinarios (){
         try{
             VeterinarioController vistaVeterinario = (VeterinarioController) cambiarEscena ("VeterinarioView.fxml", 1025, 560);
             vistaVeterinario.setEscenarioPrincipal (this);
         }catch (Exception e){
             e.printStackTrace();
         }
     }
     
     public void ventanaProveedores(){
         try{
             ProveedorController vistaProveedor = (ProveedorController) cambiarEscena ("ProveedorView.fxml",1025,560);
             vistaProveedor.setEscenarioPrincipal(this);
         }catch (Exception e){
             e.printStackTrace();
         }
     }
     public void ventanaVacunas(){
         try{
             VacunaController vistaVacuna = (VacunaController) cambiarEscena ("VacunaView.fxml",1025,560);
             vistaVacuna.setEscenarioPrincipal(this);
         }catch (Exception e){
             e.printStackTrace();
         }
     }
     public void ventanaEmpleados(){
         try{
             EmpleadoController vistaEmpleado = (EmpleadoController) cambiarEscena ("EmpleadoView.fxml",1025,560);
             vistaEmpleado.setEscenarioPrincipal(this);
         }catch(Exception e){
             e.printStackTrace();
         }
     }
     
     public void ventanaMascotas(){
         try{
             MascotaController vistaMascotas = (MascotaController) cambiarEscena ("MascotaView.fxml",1025,560);
             vistaMascotas.setEscenarioPrincipal(this);
         }catch(Exception e){
             e.printStackTrace();
         }
     }
     public void ventanaConsultas(){
         try{
             ConsultaController vistaConsultas = (ConsultaController) cambiarEscena ("ConsultaView.fxml",1100,620);
             vistaConsultas.setEscenarioPrincipal(this);
         }catch(Exception e){
             e.printStackTrace();
         }
     }
     public void ventanaModulos(){
         try{
             ModulosController vistaModulos = (ModulosController) cambiarEscena ("ModulosView.fxml",1100,620);
             vistaModulos.setEscenarioPrincipal(this);
         }catch(Exception e){
             e.printStackTrace();
         }
     }
     public void ventanaTratamientos(){
         try{
             TratamientoController vistaTratamiento = (TratamientoController) cambiarEscena ("TratamientosView.fxml",1100,620);
             vistaTratamiento.setEscenarioPrincipal(this);
         }catch(Exception e){
             e.printStackTrace();
         }
     }
     public void ventanaCitas(){
         try{
             CitaController vistaCita = (CitaController) cambiarEscena ("CitasView.fxml",1100,620);
             vistaCita.setEscenarioPrincipal(this);
         }catch(Exception e){
             e.printStackTrace();
         }
     }
     public void ventanaVacunaciones(){
         try{
             VacunacionController vistaVacunaciones = (VacunacionController) cambiarEscena ("VacunacionesView.fxml",1100,620);
             vistaVacunaciones.setEscenarioPrincipal(this);
         }catch(Exception e){
             e.printStackTrace();
         }
     }
     public void ventanaMedicamentos(){
         try{
                MedicamentoController vistaMedicamentos = (MedicamentoController) cambiarEscena ("MedicamentosView.fxml",1141,647);
             vistaMedicamentos.setEscenarioPrincipal(this);
         }catch(Exception e){
             e.printStackTrace();
         }
     }
     public void ventanaRecetas(){
         try{
                RecetaController vistaRecetas = (RecetaController) cambiarEscena ("RecetasView.fxml",1100,620);
             vistaRecetas.setEscenarioPrincipal(this);
         }catch(Exception e){
             e.printStackTrace();
         }
     }
     public void ventanaFacturas(){
         try{
             FacturaController vistaFacturas = (FacturaController) cambiarEscena ("FacturasView.fxml",1100,620);
             vistaFacturas.setEscenarioPrincipal(this);
         }catch(Exception e){
             e.printStackTrace();
         }
     }
     public void ventanaCompras(){
         try{
             CompraController vistaCompras = (CompraController) cambiarEscena ("ComprasView.fxml",1100,620);
             vistaCompras.setEscenarioPrincipal(this);
         }catch(Exception e){
             e.printStackTrace();
         }
     }
     public Initializable cambiarEscena(String fxml, int ancho, int alto) throws Exception{
    Initializable resultado = null;
    FXMLLoader cargadorFXML = new FXMLLoader();
    InputStream archivo = Principal.class.getResourceAsStream(PAQUETE_VISTA+fxml);
    cargadorFXML.setBuilderFactory(new JavaFXBuilderFactory());
    cargadorFXML.setLocation(Principal.class.getResource(PAQUETE_VISTA+fxml));
    escena = new Scene((AnchorPane)cargadorFXML.load(archivo),ancho,alto);
    escenarioPrincipal.setScene(escena);
    escenarioPrincipal.sizeToScene();
    resultado = (Initializable) cargadorFXML.getController();
    return resultado;
}
}
   
    
