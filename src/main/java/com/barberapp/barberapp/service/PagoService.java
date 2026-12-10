package com.barberapp.barberapp.service;

import com.barberapp.barberapp.domain.Cita;
import com.barberapp.barberapp.domain.MetodoPago;
import com.barberapp.barberapp.domain.Pago;
import com.barberapp.barberapp.repository.PagoRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PagoService {

    private static final ZoneId ZONA =
            ZoneId.of("America/Costa_Rica");

    private final PagoRepository pagoRepository;
    private final MessageSource messageSource;

    @Transactional
    public Pago registrarPago(Cita cita, MetodoPago metodo) {

        if (cita == null || cita.getIdCita() == null) {
            throw new IllegalArgumentException(
                    obtenerMensaje("pago.error.cita"));
        }

        if (metodo == null) {
            throw new IllegalArgumentException(
                    obtenerMensaje("pago.error.metodo"));
        }

        if (pagoRepository.findByCitaIdCita(cita.getIdCita()).isPresent()) {
            throw new IllegalStateException(
                    obtenerMensaje("pago.error.duplicado"));
        }

        BigDecimal monto = cita.getServicio().getPrecio();

        if (monto == null || monto.signum() <= 0) {
            throw new IllegalStateException(
                    obtenerMensaje("pago.error.monto"));
        }

        Pago pago = new Pago();

        pago.setCita(cita);
        pago.setMonto(monto);
        pago.setMetodo(metodo);
        pago.setFechaPago(LocalDateTime.now(ZONA));

        return pagoRepository.save(pago);
    }

    @Transactional(readOnly = true)
    public Optional<Pago> buscarPorCita(Long idCita) {
        return pagoRepository.findByCitaIdCita(idCita);
    }

    private String obtenerMensaje(String clave) {
        return messageSource.getMessage(
                clave,
                null,
                LocaleContextHolder.getLocale());
    }
}