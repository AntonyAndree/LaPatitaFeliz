package org.antonytun.bean;

public class Proveedor {
    private int codigoProvedor;
    private String nombreProveedorr;
    private String apellidoProveedor;
    private String telefonoProvedor;
    private String correoProveedorr;

    public Proveedor() {
    }

    public Proveedor(int codigoProveedor, String nombreProveedor, String apellidoProveedor, String telefonoProveedor, String correoProveedor) {
        this.codigoProvedor = codigoProveedor;
        this.nombreProveedorr = nombreProveedor;
        this.apellidoProveedor = apellidoProveedor;
        this.telefonoProvedor = telefonoProveedor;
        this.correoProveedorr = correoProveedorr;
    }

    public int getCodigoProveedor() {
        return codigoProvedor;
    }

    public void setCodigoProveedor(int codigoProveedor) {
        this.codigoProvedor = codigoProveedor;
    }

    public String getNombreProveedor() {
        return nombreProveedorr;
    }

    public void setNombreProveedor(String nombreProveedor) {
        this.nombreProveedorr = nombreProveedor;
    }

    public String getApellidoProveedor() {
        return apellidoProveedor;
    }

    public void setApellidoProveedor(String apellidoProveedor) {
        this.apellidoProveedor = apellidoProveedor;
    }

    public String getTelefonoProveedor() {
        return telefonoProvedor;
    }

    public void setTelefonoProveedor(String telefonoProveedor) {
        this.telefonoProvedor = telefonoProveedor;
    }

    public String getCorreoProveedor() {
        return correoProveedorr;
    }

    public void setCorreoProveedor(String correoProveedor) {
        this.correoProveedorr = correoProveedor;
    }

    @Override
    public String toString() {
        return codigoProvedor + " | " + nombreProveedorr + " " + apellidoProveedor + " | " + telefonoProvedor + " | " + correoProveedorr;
    }
}
