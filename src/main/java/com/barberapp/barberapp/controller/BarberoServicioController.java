package com.barberapp.barberapp.controller;

import com.barberapp.barberapp.domain.Barbero;
import com.barberapp.barberapp.domain.BarberoServicio;
import com.barberapp.barberapp.domain.Servicio;
import com.barberapp.barberapp.service.BarberoService;
import com.barberapp.barberapp.service.BarberoServicioService;
import com.barberapp.barberapp.service.ServicioService;
import java.util.List;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/barberos/servicios")
@RequiredArgsConstructor
public class BarberoServicioController {

    private final BarberoService barberoService;
    private final ServicioService servicioService;
    private final BarberoServicioService barberoServicioService;
    private final MessageSource messageSource;

    @GetMapping
    public String listado(
            @RequestParam Integer idBarbero,
            Model model,
            RedirectAttributes redirect) {

        Optional<Barbero> barbero = barberoService.listarTodos()
                .stream()
                .filter(b -> b.getIdBarbero().equals(idBarbero))
                .findFirst();

        if (barbero.isEmpty()) {
            redirect.addFlashAttribute(
                    "error",
                    obtenerMensaje("asignacion.error.barbero"));

            return "redirect:/admin/barberos";
        }

        List<BarberoServicio> asignaciones =
                barberoServicioService.listarServiciosPorBarbero(
                        idBarbero);

        List<Integer> serviciosAsignados = asignaciones.stream()
                .map(a -> a.getServicio().getIdServicio())
                .toList();

        List<Servicio> serviciosDisponibles =
                servicioService.listarActivos()
                        .stream()
                        .filter(s -> !serviciosAsignados.contains(
                                s.getIdServicio()))
                        .toList();

        model.addAttribute("barbero", barbero.get());
        model.addAttribute("asignaciones", asignaciones);
        model.addAttribute("serviciosDisponibles",
                serviciosDisponibles);

        return "admin/barbero-servicios";
    }

    @PostMapping("/asignar")
    public String asignar(
            @RequestParam Integer idBarbero,
            @RequestParam Integer idServicio,
            RedirectAttributes redirect) {

        try {

            barberoServicioService.asignarServicio(
                    idBarbero, idServicio);

            redirect.addFlashAttribute(
                    "todoOk",
                    obtenerMensaje("asignacion.exito.guardar"));

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/barberos/servicios?idBarbero="
                + idBarbero;
    }

    @PostMapping("/eliminar")
    public String eliminar(
            @RequestParam Integer idBarberoServicio,
            @RequestParam Integer idBarbero,
            RedirectAttributes redirect) {

        try {

            barberoServicioService.eliminarAsignacion(
                    idBarberoServicio, idBarbero);

            redirect.addFlashAttribute(
                    "todoOk",
                    obtenerMensaje("asignacion.exito.eliminar"));

        } catch (IllegalArgumentException | IllegalStateException e) {

            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/barberos/servicios?idBarbero="
                + idBarbero;
    }

    private String obtenerMensaje(String clave) {
        return messageSource.getMessage(
                clave,
                null,
                LocaleContextHolder.getLocale());
    }
}