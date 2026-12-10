package com.barberapp.barberapp.controller;

import com.barberapp.barberapp.domain.EstadoCita;
import com.barberapp.barberapp.service.BarberoService;
import com.barberapp.barberapp.service.CitaService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/citas")
public class CitaAdminController {

    private final CitaService citaService;
    private final BarberoService barberoService;

    @GetMapping
    public String listado(@RequestParam(required = false)
                          @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                          @RequestParam(required = false) Integer idBarbero,
                          @RequestParam(required = false) EstadoCita estado,
                          Model model) {

        model.addAttribute("citas", citaService.buscarConFiltros(fecha, idBarbero, estado));
        model.addAttribute("barberos", barberoService.listarTodos());
        model.addAttribute("estados", EstadoCita.values());
        model.addAttribute("fecha", fecha);
        model.addAttribute("idBarbero", idBarbero);
        model.addAttribute("estado", estado);
        return "admin/citas";
    }

    @PostMapping("/estado")
    public String cambiarEstado(@RequestParam Long idCita,
                                @RequestParam EstadoCita nuevoEstado,
                                @RequestParam(required = false)
                                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                @RequestParam(required = false) Integer idBarbero,
                                @RequestParam(required = false) EstadoCita estado,
                                RedirectAttributes redirect) {
        try {
            citaService.cambiarEstado(idCita, nuevoEstado);
            redirect.addFlashAttribute("todoOk", "Estado de la cita actualizado correctamente.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        // Se conservan los filtros que el administrador tenía aplicados.
        if (fecha != null) {
            redirect.addAttribute("fecha", fecha.toString());
        }
        if (idBarbero != null) {
            redirect.addAttribute("idBarbero", idBarbero);
        }
        if (estado != null) {
            redirect.addAttribute("estado", estado);
        }
        return "redirect:/admin/citas";
    }
}
