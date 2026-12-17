package com.biblioteca.svc_miembros.service;

import com.biblioteca.svc_miembros.dto.MiembroRespuestaDTO;
import com.biblioteca.svc_miembros.model.Miembro;
import com.biblioteca.svc_miembros.repository.MiembroRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class MiembrosService {

    private final MiembroRepository miembroRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private static final String CACHE_PREFIX = "miembro:";
    private static final long TTL_SEGUNDOS = 120;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    public MiembrosService(MiembroRepository miembroRepository, RedisTemplate<String, Object> redisTemplate) {
        this.miembroRepository = miembroRepository;
        this.redisTemplate = redisTemplate;
    }

    @PostConstruct
    public void cargarDatosIniciales() {
        String idInicial = "M001";
        if (!miembroRepository.existsById(idInicial)) {
            Miembro inicial = new Miembro(
                    idInicial,
                    "Carla Mendoza",
                    "carla.mendoza@uisrael.edu.ec",
                    "ESTUDIANTE",
                    "Mon Jan 12 2026",
                    0
            );
            miembroRepository.save(inicial);
        }
    }

    public Miembro crearMiembro(Miembro miembro) {
        if (miembro.getId() == null || miembro.getId().isBlank()) {
            long total = miembroRepository.count() + 1;
            miembro.setId(String.format("M%03d", total));
        }
        if (miembro.getFechaRegistro() == null) {
            miembro.setFechaRegistro(LocalDate.now().format(FORMATTER));
        }
        if (miembro.getPrestamosActivos() == null) {
            miembro.setPrestamosActivos(0);
        }
        return miembroRepository.save(miembro);
    }

    public MiembroRespuestaDTO obtenerMiembroPorId(String id) {
        long inicio = System.currentTimeMillis();
        String cacheKey = CACHE_PREFIX + id;

        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof Miembro miembroCache) {
            long elapsed = Math.max(System.currentTimeMillis() - inicio, 2);
            Long ttlRestante = redisTemplate.getExpire(cacheKey, TimeUnit.SECONDS);
            return new MiembroRespuestaDTO("CACHE Redis (~" + elapsed + "ms)", ttlRestante, miembroCache);
        }

        Optional<Miembro> miembroOpt = miembroRepository.findById(id);
        if (miembroOpt.isEmpty()) {
            return null;
        }

        Miembro miembroBD = miembroOpt.get();
        redisTemplate.opsForValue().set(cacheKey, miembroBD, TTL_SEGUNDOS, TimeUnit.SECONDS);
        long elapsed = System.currentTimeMillis() - inicio;
        return new MiembroRespuestaDTO("BASE DE DATOS PostgreSQL (~" + elapsed + "ms)", TTL_SEGUNDOS, miembroBD);
    }
}