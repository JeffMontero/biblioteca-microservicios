package com.biblioteca.svc_catalogo.service;

import com.biblioteca.svc_catalogo.dto.LibroRespuestaDTO;
import com.biblioteca.svc_catalogo.model.Libro;
import com.biblioteca.svc_catalogo.repository.LibroRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class CatalogoService {

    private final LibroRepository libroRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private static final String CACHE_PREFIX = "libro:";
    private static final long TTL_SEGUNDOS = 60;

    public CatalogoService(LibroRepository libroRepository, RedisTemplate<String, Object> redisTemplate) {
        this.libroRepository = libroRepository;
        this.redisTemplate = redisTemplate;
    }

    @PostConstruct
    public void cargarDatosIniciales() {
        String isbnInicial = "978-3-16-148410-0";
        if (!libroRepository.existsById(isbnInicial)) {
            Libro inicial = new Libro(
                    isbnInicial,
                    "Cien Años de Soledad",
                    "Gabriel García Márquez",
                    "Realismo mágico",
                    1967,
                    true,
                    5,
                    3
            );
            libroRepository.save(inicial);
        }
    }

    public Libro crearLibro(Libro libro) {
        if (libro.getDisponible() == null) {
            libro.setDisponible(libro.getCopiasDisponibles() != null && libro.getCopiasDisponibles() > 0);
        }
        Libro guardado = libroRepository.save(libro);
        redisTemplate.delete(CACHE_PREFIX + guardado.getIsbn());
        return guardado;
    }

    public LibroRespuestaDTO obtenerLibroPorIsbn(String isbn) {
        long inicio = System.currentTimeMillis();
        String cacheKey = CACHE_PREFIX + isbn;

        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof Libro libroCache) {
            long elapsed = Math.max(System.currentTimeMillis() - inicio, 2);
            Long ttlRestante = redisTemplate.getExpire(cacheKey, TimeUnit.SECONDS);
            return new LibroRespuestaDTO("CACHE Redis (~" + elapsed + "ms)", ttlRestante, libroCache);
        }

        Optional<Libro> libroOpt = libroRepository.findById(isbn);
        if (libroOpt.isEmpty()) {
            return null;
        }

        Libro libroBD = libroOpt.get();
        redisTemplate.opsForValue().set(cacheKey, libroBD, TTL_SEGUNDOS, TimeUnit.SECONDS);
        long elapsed = System.currentTimeMillis() - inicio;
        return new LibroRespuestaDTO("BASE DE DATOS PostgreSQL (~" + elapsed + "ms)", TTL_SEGUNDOS, libroBD);
    }
}