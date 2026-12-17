package com.biblioteca.svc_prestamos.dto;

import com.biblioteca.svc_prestamos.model.Prestamo;

public class PrestamoRespuestaDTO {
    private String fuente;
    private Long ttlSegundos;
    private Prestamo datos;

    public PrestamoRespuestaDTO() {}

    public PrestamoRespuestaDTO(String fuente, Long ttlSegundos, Prestamo datos) {
        this.fuente = fuente;
        this.ttlSegundos = ttlSegundos;
        this.datos = datos;
    }

    public String getFuente() { return fuente; }
    public void setFuente(String fuente) { this.fuente = fuente; }
    public Long getTtlSegundos() { return ttlSegundos; }
    public void setTtlSegundos(Long ttlSegundos) { this.ttlSegundos = ttlSegundos; }
    public Prestamo getDatos() { return datos; }
    public void setDatos(Prestamo datos) { this.datos = datos; }
}