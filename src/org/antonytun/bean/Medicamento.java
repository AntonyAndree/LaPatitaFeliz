package org.antonytun.bean;

import java.util.Date;


public class Medicamento {
  private int codigoMedicamento;
  private String nombreMedicamento;
  private String descripcion;
  private int stock;
  private Float precioUnitario;
  private Date fechaVencimiento;
  private int codigoProveedor;

    public Medicamento() {
    }

    public Medicamento(int codigoMedicamento, String nombreMedicamento, String descripcion, int stock, Float precioUnitario, Date fechaVencimiento, int codigoProveedor) {
        this.codigoMedicamento = codigoMedicamento;
        this.nombreMedicamento = nombreMedicamento;
        this.descripcion = descripcion;
        this.stock = stock;
        this.precioUnitario = precioUnitario;
        this.fechaVencimiento = fechaVencimiento;
        this.codigoProveedor = codigoProveedor;
    }

    public int getCodigoMedicamento() {
        return codigoMedicamento;
    }

    public void setCodigoMedicamento(int codigoMedicamento) {
        this.codigoMedicamento = codigoMedicamento;
    }

    public String getNombreMedicamento() {
        return nombreMedicamento;
    }

    public void setNombreMedicamento(String nombreMedicamento) {
        this.nombreMedicamento = nombreMedicamento;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public Float getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(Float precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public Date getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(Date fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public int getCodigoProveedor() {
        return codigoProveedor;
    }

    public void setCodigoProveedor(int codigoProveedor) {
        this.codigoProveedor = codigoProveedor;
    }
    
     @Override
    public String toString() {
    return codigoMedicamento + " | " + nombreMedicamento + " " + descripcion + " | " + stock + " | " + precioUnitario + " | " + fechaVencimiento + " | " + codigoProveedor;
}
  
  
}
