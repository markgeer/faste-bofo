package com.idgs15.faste_back.repository;

import java.util.List;

import com.idgs15.faste_back.entity.RetoCumplido;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RetoCumplidoRepository extends JpaRepository<RetoCumplido, Integer> {
    List<RetoCumplido> findByUsuarioIdOrderByFechaSubidaDesc(Integer usuarioId);
    boolean existsByRetoDiarioId(Integer retoDiarioId);
}