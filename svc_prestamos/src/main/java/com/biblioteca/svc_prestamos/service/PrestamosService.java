package com.biblioteca.svc_prestamos.service;

import com.biblioteca.svc_prestamos.dto.PrestamoRespuestaDTO;
import com.biblioteca.svc_prestamos.model.Prestamo;
import com.biblioteca.svc_prestamos.repository.PrestamoRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class PrestamosService {

    private final PrestamoRepository prestamoRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private static final String CACHE_PREFIX = "prestamo:";
    private static final long TTL_SEGUNDOS = 60;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH);

    public PrestamosService(PrestamoRepository prestamoRepository, RedisTemplate<String, Object> redisTemplate) {
        this.prestamoRepository = prestamoRepository;
        this.redisTemplate = redisTemplate;
    }

    @PostConstruct
    public void cargarDatosIniciales() {
        String idInicial = "PRE-1780676532330";
        if (!prestamoRepository.existsById(idInicial)) {
            Prestamo inicial = new Prestamo(
                    idInicial,
                    "978-3-16-148410-0",
                    "M001",
                    "Fri Jun 05 2026",
                    "Fri Jun 19 2026",
                    null,
                    "ACTIVO"
            );
            prestamoRepository.save(inicial);
        }
    }

    public Prestamo crearPrestamo(Prestamo prestamo) {
        if (prestamo.getId() == null || prestamo.getId().isBlank()) {
            prestamo.setId("PRE-" + System.currentTimeMillis());
        }
        LocalDate hoy = LocalDate.now();
        if (prestamo.getFechaPrestamo() == null) {
            prestamo.setFechaPrestamo(hoy.format(FORMATTER));
        }
        if (prestamo.getFechaDevolucionEstimada() == null) {
            prestamo.setFechaDevolucionEstimada(hoy.plusDays(14).format(FORMATTER));
        }
        prestamo.setFechaDevolucionReal(null);
        prestamo.setEstado("ACTIVO");

        return prestamoRepository.save(prestamo);
    }

    public PrestamoRespuestaDTO obtenerPrestamoPorId(String id) {
        long inicio = System.currentTimeMillis();
        String cacheKey = CACHE_PREFIX + id;

        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof Prestamo prestamoCache) {
            long elapsed = Math.max(System.currentTimeMillis() - inicio, 2);
            Long ttlRestante = redisTemplate.getExpire(cacheKey, TimeUnit.SECONDS);
            return new PrestamoRespuestaDTO("CACHE Redis (~" + elapsed + "ms)", ttlRestante, prestamoCache);
        }

        Optional<Prestamo> prestamoOpt = prestamoRepository.findById(id);
        if (prestamoOpt.isEmpty()) {
            return null;
        }

        Prestamo prestamoBD = prestamoOpt.get();
        redisTemplate.opsForValue().set(cacheKey, prestamoBD, TTL_SEGUNDOS, TimeUnit.SECONDS);
        long elapsed = System.currentTimeMillis() - inicio;
        return new PrestamoRespuestaDTO("BASE DE DATOS PostgreSQL (~" + elapsed + "ms)", TTL_SEGUNDOS, prestamoBD);
    }

    public Prestamo devolverPrestamo(String id) {
        Optional<Prestamo> prestamoOpt = prestamoRepository.findById(id);
        if (prestamoOpt.isEmpty()) {
            return null;
        }
        Prestamo prestamo = prestamoOpt.get();
        prestamo.setFechaDevolucionReal(LocalDate.now().format(FORMATTER));
        prestamo.setEstado("DEVUELTO");

        Prestamo actualizado = prestamoRepository.save(prestamo);
        redisTemplate.delete(CACHE_PREFIX + id);
        return actualizado;
    }
}