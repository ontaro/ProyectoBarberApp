package com.barberapp.barberapp.controller;

import com.barberapp.barberapp.domain.Servicio;
import com.barberapp.barberapp.service.BarberoService;
import com.barberapp.barberapp.service.BarberoServicioService;
import com.barberapp.barberapp.service.ServicioService;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
@RequestMapping("/reservar/barbero")
public class SeleccionBarberoController {

    private final BarberoService barberoService;
    private final ServicioService servicioService;
    private final BarberoServicioService barberoServicioService;
    private final MessageSource messageSource;

    @GetMapping
    public String paso2(
            @RequestParam(required = false) Integer servicioId,
            Model model) {

        if (servicioId == null) {
            return "redirect:/reservar";
        }

        Optional<Servicio> servicio =
                servicioService.buscarActivo(servicioId);

        if (servicio.isEmpty()) {
            return "redirect:/reservar";
        }

        model.addAttribute("servicioId", servicioId);
        model.addAttribute("servicio", servicio.get());

        model.addAttribute("barberos",
                barberoServicioService
                        .listarBarberosPorServicio(servicioId));

        return "reservar/barbero";
    }

    @PostMapping
    public String continuar(
            @RequestParam Integer servicioId,
            @RequestParam(required = false) Integer barberoId,
            Model model) {

        Optional<Servicio> servicio =
                servicioService.buscarActivo(servicioId);

        if (servicio.isEmpty()) {
            return "redirect:/reservar";
        }

        if (barberoId == null
                || barberoService.buscarActivo(barberoId).isEmpty()
                || !barberoServicioService.existeAsignacion(
                        barberoId, servicioId)) {

            model.addAttribute("servicioId", servicioId);
            model.addAttribute("servicio", servicio.get());

            model.addAttribute("barberos",
                    barberoServicioService
                            .listarBarberosPorServicio(servicioId));

            model.addAttribute("error",
                    obtenerMensaje("reserva.barbero.error.seleccion"));

            return "reservar/barbero";
        }

        return "redirect:/reservar/fecha?servicioId="
                + servicioId + "&barberoId=" + barberoId;
    }

    private String obtenerMensaje(String clave) {
        return messageSource.getMessage(
                clave,
                null,
                LocaleContextHolder.getLocale());
    }
}