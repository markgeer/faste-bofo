package com.idgs15.faste_back.controller;

import com.idgs15.faste_back.dto.request.RetoCumplidoRequest;
import com.idgs15.faste_back.entity.RetoCumplido;
import com.idgs15.faste_back.repository.RetoCumplidoRepository;
import com.idgs15.faste_back.repository.RetoDiarioRepository;
import com.idgs15.faste_back.repository.UsuarioRepository;
import com.idgs15.faste_back.util.Fechas;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/retos-cumplidos")
public class RetoCumplidoController {

    private final RetoCumplidoRepository retoCumplidoRepository;
    private final RetoDiarioRepository retoDiarioRepository;
    private final UsuarioRepository usuarioRepository;

    public RetoCumplidoController(RetoCumplidoRepository retoCumplidoRepository,
                                  RetoDiarioRepository retoDiarioRepository,
                                  UsuarioRepository usuarioRepository) {
        this.retoCumplidoRepository = retoCumplidoRepository;
        this.retoDiarioRepository = retoDiarioRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Sube la evidencia de un reto. La imagen ya viene subida a Cloudinary
     * (web o móvil), aquí solo se guarda su URL y su public_id.
     */
    @PostMapping
    @Transactional
    public ResponseEntity<RetoCumplido> create(@Valid @RequestBody RetoCumplidoRequest request,
                                               Authentication auth) {
        var usuario = usuarioRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));

        var retoDiario = retoDiarioRepository.findById(request.getRetoDiarioId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reto diario no encontrado"));

        // 🔐 Solo el dueño del reto puede completarlo
        if (!retoDiario.getUsuarioId().equals(usuario.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Este reto no te pertenece");
        }

        // Un reto diario solo se completa una vez (también lo protege el UNIQUE de la BD)
        if (Boolean.TRUE.equals(retoDiario.getCompletado())
                || retoCumplidoRepository.existsByRetoDiarioId(retoDiario.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este reto ya fue completado");
        }

        var ahora = Fechas.ahora();

        RetoCumplido cumplido = new RetoCumplido();
        cumplido.setRetoDiarioId(retoDiario.getId());
        cumplido.setUsuarioId(usuario.getId());
        cumplido.setImagenUrl(request.getImagenUrl().trim());
        cumplido.setImagenPublicId(request.getImagenPublicId());
        cumplido.setDescripcion(request.getDescripcion());
        cumplido.setFechaSubida(ahora);
        RetoCumplido guardado = retoCumplidoRepository.save(cumplido);

        retoDiario.setCompletado(true);
        retoDiario.setFechaCompletado(ahora);
        retoDiarioRepository.save(retoDiario);

        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    // Historial del usuario autenticado (más recientes primero)
    @GetMapping("/usuario")
    public List<RetoCumplido> getByUsuario(Authentication auth) {
        var usuario = usuarioRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
        return retoCumplidoRepository.findByUsuarioIdOrderByFechaSubidaDesc(usuario.getId());
    }

    // 🔐 Todos los retos cumplidos: solo admin
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<RetoCumplido> getAll() {
        return retoCumplidoRepository.findAll();
    }
}
