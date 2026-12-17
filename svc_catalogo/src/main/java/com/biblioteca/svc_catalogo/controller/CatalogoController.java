package com.biblioteca.svc_catalogo.controller;

import com.biblioteca.svc_catalogo.dto.LibroRespuestaDTO;
import com.biblioteca.svc_catalogo.model.Libro;
import com.biblioteca.svc_catalogo.service.CatalogoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/catalogo/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
                "servicio", "svc_catalogo",
                "estado", "UP",
                "puerto", "8091"
        ));
    }

    @PostMapping("/libros")
    public ResponseEntity<Libro> crearLibro(@RequestBody Libro libro) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogoService.crearLibro(libro));
    }

    @GetMapping("/libros/{isbn}")
    public ResponseEntity<?> obtenerLibro(@PathVariable String isbn) {
        LibroRespuestaDTO respuesta = catalogoService.obtenerLibroPorIsbn(isbn);
        if (respuesta == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Libro no encontrado con ISBN: " + isbn));
        }
        return ResponseEntity.ok(respuesta);
    }
}