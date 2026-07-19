package org.antonytun.bean;

import java.util.Date;


public class Consulta {
    private int codigoConsulta;
    private Date fechaConsulta;
    private String motivo;
    private String diagnostico;
    private String observaciones;
    private int codigoMascota;
    private int codigoVeterinario;

    public Consulta() {
    }

    public Consulta(int codigoConsulta, Date fechaConsulta, String motivo, String diagnostico, String observaciones, int codigoMascota, int codigoVeterinario) {
        this.codigoConsulta = codigoConsulta;
        this.fechaConsulta = fechaConsulta;
        this.motivo = motivo;
        this.diagnostico = diagnostico;
        this.observaciones = observaciones;
        this.codigoMascota = codigoMascota;
        this.codigoVeterinario = codigoVeterinario;
    }

    public int getCodigoConsulta() {
        return codigoConsulta;
    }

    public void setCodigoConsulta(int codigoConsulta) {
        this.codigoConsulta = codigoConsulta;
    }

    public Date getFechaConsulta() {
        return fechaConsulta;
    }

    public void setFechaConsulta(Date fechaConsulta) {
        this.fechaConsulta = fechaConsulta;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public int getCodigoMascota() {
        return codigoMascota;
    }

    public void setCodigoMascota(int codigoMascota) {
        this.codigoMascota = codigoMascota;
    }

    public int getCodigoVeterinario() {
        return codigoVeterinario;
    }

    public void setCodigoVeterinario(int codigoVeterinario) {
        this.codigoVeterinario = codigoVeterinario;
    }

    @Override
    public String toString() {
    return codigoConsulta + " | " + fechaConsulta + " " + motivo + " | " + diagnostico + " | " + observaciones + " | " + codigoMascota + " | " + codigoVeterinario ;
}
    
    
    
}
