package com.biblioteca.svc_catalogo.dto;

import com.biblioteca.svc_catalogo.model.Libro;

public class LibroRespuestaDTO {
    private String fuente;
    private Long ttlSegundos;
    private Libro datos;

    public LibroRespuestaDTO() {}

    public LibroRespuestaDTO(String fuente, Long ttlSegundos, Libro datos) {
        this.fuente = fuente;
        this.ttlSegundos = ttlSegundos;
        this.datos = datos;
    }

    public String getFuente() { return fuente; }
    public void setFuente(String fuente) { this.fuente = fuente; }
    public Long getTtlSegundos() { return ttlSegundos; }
    public void setTtlSegundos(Long ttlSegundos) { this.ttlSegundos = ttlSegundos; }
    public Libro getDatos() { return datos; }
    public void setDatos(Libro datos) { this.datos = datos; }
}