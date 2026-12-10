package com.barberapp.barberapp.service;

import com.barberapp.barberapp.domain.Cita;
import com.barberapp.barberapp.domain.EstadoCita;
import com.barberapp.barberapp.domain.Resena;
import com.barberapp.barberapp.repository.CitaRepository;
import com.barberapp.barberapp.repository.ResenaRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ResenaService {

    private static final ZoneId ZONA =
            ZoneId.of("America/Costa_Rica");

    private final ResenaRepository resenaRepository;
    private final CitaRepository citaRepository;
    private final MessageSource messageSource;

    @Transactional
    public Resena registrarResena(Long idCita,
            String correoCliente,
            Integer calificacion,
            String comentario) {

        Cita cita = citaRepository.findById(idCita)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                obtenerMensaje("resena.error.cita")));

        if (!cita.getCliente().getCorreo()
                .equalsIgnoreCase(correoCliente)) {

            throw new IllegalArgumentException(
                    obtenerMensaje("resena.error.propietario"));
        }

        if (cita.getEstado() != EstadoCita.COMPLETADA) {
            throw new IllegalStateException(
                    obtenerMensaje("resena.error.estado"));
        }

        if (resenaRepository.existsByCitaIdCita(idCita)) {
            throw new IllegalStateException(
                    obtenerMensaje("resena.error.duplicada"));
        }

        if (calificacion == null
                || calificacion < 1
                || calificacion > 5) {

            throw new IllegalArgumentException(
                    obtenerMensaje("resena.error.calificacion"));
        }

        if (comentario != null) {
            comentario = comentario.trim();

            if (comentario.length() > 255) {
                throw new IllegalArgumentException(
                        obtenerMensaje("resena.error.comentario"));
            }

            if (comentario.isEmpty()) {
                comentario = null;
            }
        }

        Resena resena = new Resena();

        resena.setCita(cita);
        resena.setCalificacion(calificacion);
        resena.setComentario(comentario);
        resena.setFecha(LocalDate.now(ZONA));

        return resenaRepository.save(resena);
    }

    @Transactional(readOnly = true)
    public boolean existeResena(Long idCita) {
        return resenaRepository.existsByCitaIdCita(idCita);
    }

    private String obtenerMensaje(String clave) {
        return messageSource.getMessage(
                clave,
                null,
                LocaleContextHolder.getLocale());
    }
}