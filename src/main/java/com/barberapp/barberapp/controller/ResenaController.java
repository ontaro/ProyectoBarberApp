package com.barberapp.barberapp.controller;

import com.barberapp.barberapp.domain.Cita;
import com.barberapp.barberapp.domain.EstadoCita;
import com.barberapp.barberapp.service.CitaService;
import com.barberapp.barberapp.service.ResenaService;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reservar/resena")
@RequiredArgsConstructor
public class ResenaController {

    private final CitaService citaService;
    private final ResenaService resenaService;
    private final MessageSource messageSource;

    @GetMapping
    public String mostrarFormulario(
            @RequestParam Long citaId,
            Authentication authentication,
            Model model,
            RedirectAttributes redirect) {

        Optional<Cita> cita = citaService.buscarDeCliente(
                citaId, authentication.getName());

        if (cita.isEmpty()) {
            redirect.addFlashAttribute("error",
                    obtenerMensaje("resena.error.acceso"));

            return "redirect:/mis-citas";
        }

        if (cita.get().getEstado() != EstadoCita.COMPLETADA) {
            redirect.addFlashAttribute("error",
                    obtenerMensaje("resena.error.estado"));

            return "redirect:/mis-citas";
        }

        if (resenaService.existeResena(citaId)) {
            redirect.addFlashAttribute("error",
                    obtenerMensaje("resena.error.duplicada"));

            return "redirect:/mis-citas";
        }

        model.addAttribute("cita", cita.get());

        return "reservar/resena";
    }

    @PostMapping("/guardar")
    public String guardarResena(
            @RequestParam Long citaId,
            @RequestParam(required = false) Integer calificacion,
            @RequestParam(required = false) String comentario,
            Authentication authentication,
            RedirectAttributes redirect) {

        try {
            resenaService.registrarResena(
                    citaId,
                    authentication.getName(),
                    calificacion,
                    comentario);

            redirect.addFlashAttribute("todoOk",
                    obtenerMensaje("resena.exito"));

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirect.addFlashAttribute("error", e.getMessage());

        } catch (DataIntegrityViolationException e) {

            redirect.addFlashAttribute("error",
                    obtenerMensaje("resena.error.guardar"));
        }

        return "redirect:/mis-citas";
    }

    private String obtenerMensaje(String clave) {
        return messageSource.getMessage(
                clave,
                null,
                LocaleContextHolder.getLocale());
    }
}