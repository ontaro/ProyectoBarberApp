package com.barberapp.barberapp.controller;

import com.barberapp.barberapp.domain.Usuario;
import com.barberapp.barberapp.service.CitaService;
import com.barberapp.barberapp.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Optional;

@Controller
@RequiredArgsConstructor
@RequestMapping("/barbero")
public class AgendaBarberoController {

    private final UsuarioService usuarioService;
    private final CitaService citaService;

    @GetMapping("/agenda")
    public String agenda(@RequestParam(required = false)
                         @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                         Authentication authentication,
                         Model model) {

        Optional<Usuario> usuario = usuarioService.buscarPorCorreo(authentication.getName());
        if (usuario.isEmpty() || usuario.get().getBarbero() == null) {
            return "redirect:/acceso_denegado";
        }

        if (fecha == null) {
            fecha = citaService.hoy();
        }

        model.addAttribute("barbero", usuario.get().getBarbero());
        model.addAttribute("fecha", fecha);
        model.addAttribute("hoy", citaService.hoy());
        model.addAttribute("ahora", citaService.ahora());
        model.addAttribute("citas", citaService.agendaBarbero(usuario.get().getBarbero().getIdBarbero(), fecha));
        return "barbero/agenda";
    }

    @PostMapping("/agenda/completar")
    public String completar(@RequestParam Long idCita,
                            @RequestParam(required = false)
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                            Authentication authentication,
                            RedirectAttributes redirect) {

        Optional<Usuario> usuario = usuarioService.buscarPorCorreo(authentication.getName());
        if (usuario.isEmpty() || usuario.get().getBarbero() == null) {
            return "redirect:/acceso_denegado";
        }

        try {
            citaService.completar(idCita, usuario.get().getBarbero().getIdBarbero());
            redirect.addFlashAttribute("todoOk", "La cita fue marcada como completada.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        if (fecha != null) {
            redirect.addAttribute("fecha", fecha.toString());
        }
        return "redirect:/barbero/agenda";
    }
}