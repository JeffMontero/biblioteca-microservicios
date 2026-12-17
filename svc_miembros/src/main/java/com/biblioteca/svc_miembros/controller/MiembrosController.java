package com.biblioteca.svc_miembros.controller;

import com.biblioteca.svc_miembros.dto.MiembroRespuestaDTO;
import com.biblioteca.svc_miembros.model.Miembro;
import com.biblioteca.svc_miembros.service.MiembrosService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class MiembrosController {

    private final MiembrosService miembrosService;

    public MiembrosController(MiembrosService miembrosService) {
        this.miembrosService = miembrosService;
    }

    @GetMapping("/miembros/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
                "servicio", "svc_miembros",
                "estado", "UP",
                "puerto", "8093"
        ));
    }

    @PostMapping("/miembros")
    public ResponseEntity<Miembro> crearMiembro(@RequestBody Miembro miembro) {
        return ResponseEntity.status(HttpStatus.CREATED).body(miembrosService.crearMiembro(miembro));
    }

    @GetMapping("/miembros/{id}")
    public ResponseEntity<?> obtenerMiembro(@PathVariable String id) {
        MiembroRespuestaDTO respuesta = miembrosService.obtenerMiembroPorId(id);
        if (respuesta == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Miembro no encontrado con ID: " + id));
        }
        return ResponseEntity.ok(respuesta);
    }
}