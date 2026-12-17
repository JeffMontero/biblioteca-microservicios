package com.biblioteca.svc_miembros.dto;

import com.biblioteca.svc_miembros.model.Miembro;

public class MiembroRespuestaDTO {
    private String fuente;
    private Long ttlSegundos;
    private Miembro datos;

    public MiembroRespuestaDTO() {}

    public MiembroRespuestaDTO(String fuente, Long ttlSegundos, Miembro datos) {
        this.fuente = fuente;
        this.ttlSegundos = ttlSegundos;
        this.datos = datos;
    }

    public String getFuente() { return fuente; }
    public void setFuente(String fuente) { this.fuente = fuente; }
    public Long getTtlSegundos() { return ttlSegundos; }
    public void setTtlSegundos(Long ttlSegundos) { this.ttlSegundos = ttlSegundos; }
    public Miembro getDatos() { return datos; }
    public void setDatos(Miembro datos) { this.datos = datos; }
}