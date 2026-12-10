package com.barberapp.barberapp.controller;

import com.barberapp.barberapp.domain.Cita;
import com.barberapp.barberapp.service.CitaService;
import com.barberapp.barberapp.service.ResenaService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class MisCitasController {

    private final CitaService citaService;
    private final ResenaService resenaService;

    @GetMapping("/mis-citas")
    public String misCitas(Authentication authentication, Model model) {

        String correoCliente = authentication.getName();

        List<Cita> citas
                = citaService.obtenerCitasFuturas(correoCliente);

        List<Cita> citasCompletadas
                = citaService.obtenerCitasCompletadas(correoCliente);

        List<Long> citasValoradas = citasCompletadas.stream()
                .map(Cita::getIdCita)
                .filter(resenaService::existeResena)
                .toList();

        model.addAttribute("citas", citas);
        model.addAttribute("citasCompletadas", citasCompletadas);
        model.addAttribute("citasValoradas", citasValoradas);

        return "reservar/mis-citas";
    }

    @PostMapping("/mis-citas/cancelar")
    public String cancelar(@RequestParam Long idCita,
                           Authentication authentication,
                           RedirectAttributes redirect) {
        try {
            citaService.cancelar(idCita, authentication.getName());
            redirect.addFlashAttribute(
                    "todoOk",
                    "La cita fue cancelada correctamente."
            );
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/mis-citas";
    }
}