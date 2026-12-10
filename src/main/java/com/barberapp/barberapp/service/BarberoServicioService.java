package com.barberapp.barberapp.service;

import com.barberapp.barberapp.domain.Barbero;
import com.barberapp.barberapp.domain.BarberoServicio;
import com.barberapp.barberapp.domain.Servicio;
import com.barberapp.barberapp.repository.BarberoRepository;
import com.barberapp.barberapp.repository.BarberoServicioRepository;
import com.barberapp.barberapp.repository.ServicioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BarberoServicioService {

    private final BarberoServicioRepository barberoServicioRepository;
    private final BarberoRepository barberoRepository;
    private final ServicioRepository servicioRepository;
    private final MessageSource messageSource;

    @Transactional(readOnly = true)
    public List<BarberoServicio> listarServiciosPorBarbero(
            Integer idBarbero) {

        return barberoServicioRepository.buscarPorBarbero(idBarbero);
    }

    @Transactional(readOnly = true)
    public List<Barbero> listarBarberosPorServicio(
            Integer idServicio) {

        Servicio servicio = servicioRepository.findById(idServicio)
                .orElseThrow(() -> new IllegalArgumentException(
                        obtenerMensaje("asignacion.error.servicio")));

        if (!servicio.isActivo()) {
            return List.of();
        }

        return barberoServicioRepository
                .buscarBarberosPorServicio(idServicio);
    }

    @Transactional(readOnly = true)
    public boolean existeAsignacion(
            Integer idBarbero, Integer idServicio) {

        return barberoServicioRepository
                .existsByBarberoIdBarberoAndServicioIdServicio(
                        idBarbero, idServicio);
    }

    @Transactional
    public BarberoServicio asignarServicio(
            Integer idBarbero, Integer idServicio) {

        Barbero barbero = barberoRepository.findById(idBarbero)
                .orElseThrow(() -> new IllegalArgumentException(
                        obtenerMensaje("asignacion.error.barbero")));

        Servicio servicio = servicioRepository.findById(idServicio)
                .orElseThrow(() -> new IllegalArgumentException(
                        obtenerMensaje("asignacion.error.servicio")));

        if (!barbero.isActivo()) {
            throw new IllegalStateException(
                    obtenerMensaje("asignacion.error.barbero.inactivo"));
        }

        if (!servicio.isActivo()) {
            throw new IllegalStateException(
                    obtenerMensaje("asignacion.error.servicio.inactivo"));
        }

        if (existeAsignacion(idBarbero, idServicio)) {
            throw new IllegalStateException(
                    obtenerMensaje("asignacion.error.duplicada"));
        }

        BarberoServicio asignacion = new BarberoServicio();

        asignacion.setBarbero(barbero);
        asignacion.setServicio(servicio);

        try {
            return barberoServicioRepository.saveAndFlush(asignacion);

        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException(
                    obtenerMensaje("asignacion.error.guardar"), e);
        }
    }

    @Transactional
    public void eliminarAsignacion(
            Integer idBarberoServicio, Integer idBarbero) {

        BarberoServicio asignacion = barberoServicioRepository
                .findById(idBarberoServicio)
                .orElseThrow(() -> new IllegalArgumentException(
                        obtenerMensaje("asignacion.error.inexistente")));

        if (!asignacion.getBarbero().getIdBarbero().equals(idBarbero)) {
            throw new IllegalArgumentException(
                    obtenerMensaje("asignacion.error.propietario"));
        }

        barberoServicioRepository.delete(asignacion);
    }

    private String obtenerMensaje(String clave) {
        return messageSource.getMessage(
                clave,
                null,
                LocaleContextHolder.getLocale());
    }
}