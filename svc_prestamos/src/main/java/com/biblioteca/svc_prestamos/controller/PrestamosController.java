package com.biblioteca.svc_prestamos.controller;

import com.biblioteca.svc_prestamos.dto.PrestamoRespuestaDTO;
import com.biblioteca.svc_prestamos.model.Prestamo;
import com.biblioteca.svc_prestamos.service.PrestamosService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class PrestamosController {

    private final PrestamosService prestamosService;

    public PrestamosController(PrestamosService prestamosService) {
        this.prestamosService = prestamosService;
    }

    @GetMapping("/prestamos/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
                "servicio", "svc_prestamos",
                "estado", "UP",
                "puerto", "8092"
        ));
    }

    @PostMapping("/prestamos")
    public ResponseEntity<Prestamo> crearPrestamo(@RequestBody Prestamo prestamo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(prestamosService.crearPrestamo(prestamo));
    }

    @GetMapping("/prestamos/{id}")
    public ResponseEntity<?> obtenerPrestamo(@PathVariable String id) {
        PrestamoRespuestaDTO respuesta = prestamosService.obtenerPrestamoPorId(id);
        if (respuesta == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Préstamo no encontrado con ID: " + id));
        }
        return ResponseEntity.ok(respuesta);
    }

    @PutMapping("/prestamos/{id}/devolver")
    public ResponseEntity<?> devolverPrestamo(@PathVariable String id) {
        Prestamo actualizado = prestamosService.devolverPrestamo(id);
        if (actualizado == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Préstamo no encontrado con ID: " + id));
        }
        return ResponseEntity.ok(actualizado);
    }
}