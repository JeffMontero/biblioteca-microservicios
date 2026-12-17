package com.biblioteca.svc_miembros.repository;

import com.biblioteca.svc_miembros.model.Miembro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MiembroRepository extends JpaRepository<Miembro, String> {
}