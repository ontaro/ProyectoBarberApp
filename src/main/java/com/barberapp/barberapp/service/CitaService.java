package com.barberapp.barberapp.service;

import com.barberapp.barberapp.domain.Barbero;
import com.barberapp.barberapp.domain.Cita;
import com.barberapp.barberapp.domain.EstadoCita;
import com.barberapp.barberapp.domain.Servicio;
import com.barberapp.barberapp.domain.Usuario;
import com.barberapp.barberapp.domain.MetodoPago;
import com.barberapp.barberapp.repository.CitaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CitaService {

    private static final ZoneId ZONA = ZoneId.of("America/Costa_Rica");
    private static final int DURACION_MINUTOS = 60;

    private final CitaRepository citaRepository;
    private final EntityManager entityManager;
    private final PagoService pagoService;
    private final MessageSource messageSource;
    private final BarberoServicioService barberoServicioService;

    public LocalDate hoy() {
        return LocalDate.now(ZONA);
    }

    @Transactional(readOnly = true)
    public List<LocalTime> horasDisponibles(Barbero barbero, LocalDate fecha) {
        List<LocalTime> disponibles = new ArrayList<>();
        LocalDate hoy = hoy();

        if (fecha.isBefore(hoy)) {
            return disponibles;
        }

        List<LocalTime> ocupadas = citaRepository.horasOcupadas(
                barbero.getIdBarbero(), fecha);

        LocalTime ahora = LocalTime.now(ZONA);
        LocalTime hora = barbero.getHoraInicio();

        while (!hora.plusMinutes(DURACION_MINUTOS)
                .isAfter(barbero.getHoraFin())) {

            boolean yaPaso = fecha.equals(hoy) && !hora.isAfter(ahora);

            if (!yaPaso && !ocupadas.contains(hora)) {
                disponibles.add(hora);
            }

            hora = hora.plusMinutes(DURACION_MINUTOS);

            if (hora.equals(LocalTime.MIDNIGHT)) {
                break;
            }
        }

        return disponibles;
    }

    @Transactional
    public void cancelar(Long idCita, String correo) {
        Cita cita = buscarDeCliente(idCita, correo)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La cita no existe."));

        if (cita.getEstado() != EstadoCita.RESERVADA) {
            throw new IllegalStateException(
                    "Solo se pueden cancelar citas reservadas.");
        }

        LocalDate hoy = hoy();

        boolean yaPaso = cita.getFecha().isBefore(hoy)
                || (cita.getFecha().equals(hoy)
                && !cita.getHora().isAfter(LocalTime.now(ZONA)));

        if (yaPaso) {
            throw new IllegalStateException(
                    "No se puede cancelar una cita que ya pasó.");
        }

        // Al quedar CANCELADA, la hora se libera sola:
        // horasOcupadas() ignora ese estado.
        cita.setEstado(EstadoCita.CANCELADA);
        citaRepository.save(cita);
    }

    @Transactional
    public Cita reservar(Usuario cliente, Servicio servicio, Barbero barbero,
            LocalDate fecha, LocalTime hora,
            MetodoPago metodoPago) {

        // Se bloquea al barbero para evitar reservas simultáneas.
        Barbero barberoActual = entityManager.find(
                Barbero.class,
                barbero.getIdBarbero(),
                LockModeType.PESSIMISTIC_WRITE);

        // Se consulta el estado actual del servicio.
        Servicio servicioActual = entityManager.find(
                Servicio.class,
                servicio.getIdServicio());

        // Validar que el barbero exista y esté activo.
        if (barberoActual == null || !barberoActual.isActivo()) {
            throw new IllegalStateException(
                    obtenerMensaje("cita.error.barberoDisponible"));
        }

        // Validar que el servicio exista y esté activo.
        if (servicioActual == null || !servicioActual.isActivo()) {
            throw new IllegalStateException(
                    obtenerMensaje("cita.error.servicioDisponible"));
        }

        // Validar que el barbero tenga asignado el servicio.
        if (!barberoServicioService.existeAsignacion(
                barberoActual.getIdBarbero(),
                servicioActual.getIdServicio())) {

            throw new IllegalStateException(
                    obtenerMensaje("cita.error.asignacion"));
        }

        // Validar la disponibilidad del horario.
        if (!horasDisponibles(barberoActual, fecha).contains(hora)) {
            throw new IllegalStateException(
                    obtenerMensaje("cita.error.horaDisponible"));
        }

        Cita cita = new Cita();

        cita.setCliente(cliente);
        cita.setServicio(servicioActual);
        cita.setBarbero(barberoActual);
        cita.setFecha(fecha);
        cita.setHora(hora);
        cita.setEstado(EstadoCita.RESERVADA);

        Cita citaGuardada = citaRepository.save(cita);

        pagoService.registrarPago(citaGuardada, metodoPago);

        return citaGuardada;
    }

    @Transactional(readOnly = true)
    public Optional<Cita> buscarDeCliente(Long idCita, String correo) {
        return citaRepository.findById(idCita)
                .filter(c -> c.getCliente().getCorreo().equals(correo));
    }

    @Transactional(readOnly = true)
    public List<Cita> obtenerCitasFuturas(String correoCliente) {
        return citaRepository.buscarCitasFuturas(
                correoCliente,
                hoy(),
                LocalTime.now(ZONA)
        );
    }

    @Transactional(readOnly = true)
    public List<Cita> buscarConFiltros(
            LocalDate fecha, Integer idBarbero, EstadoCita estado) {

        return citaRepository.buscarConFiltros(
                fecha, idBarbero, estado);
    }

    @Transactional
    public void cambiarEstado(Long idCita, EstadoCita nuevoEstado) {
        Cita cita = citaRepository.findById(idCita)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La cita no existe."));

        if (cita.getEstado() == nuevoEstado) {
            return;
        }

        // Si se reactiva una cita cancelada, la hora
        // podría haberse tomado mientras tanto.
        if (cita.getEstado() == EstadoCita.CANCELADA) {

            Integer idBarbero = cita.getBarbero().getIdBarbero();

            entityManager.find(
                    Barbero.class,
                    idBarbero,
                    LockModeType.PESSIMISTIC_WRITE);

            if (citaRepository.horasOcupadas(
                    idBarbero, cita.getFecha()).contains(cita.getHora())) {

                throw new IllegalStateException(
                        "No se puede reactivar la cita: esa hora ya fue tomada por otro cliente.");
            }
        }

        cita.setEstado(nuevoEstado);
        citaRepository.save(cita);
    }

    @Transactional(readOnly = true)
    public List<Cita> agendaBarbero(Integer idBarbero, LocalDate fecha) {
        return citaRepository.buscarAgendaBarbero(idBarbero, fecha);
    }

    @Transactional(readOnly = true)
    public List<Cita> obtenerCitasCompletadas(String correoCliente) {
        return citaRepository.buscarPorClienteYEstado(
                correoCliente,
                EstadoCita.COMPLETADA);
    }

    public LocalTime ahora() {
        return LocalTime.now(ZONA);
    }

    @Transactional
    public void completar(Long idCita, Integer idBarbero) {

        // Solo el barbero dueño de la cita puede marcarla
        // como completada.
        Cita cita = citaRepository.findById(idCita)
                .filter(c -> c.getBarbero().getIdBarbero().equals(idBarbero))
                .orElseThrow(() -> new IllegalArgumentException(
                        "La cita no existe."));

        if (cita.getEstado() != EstadoCita.RESERVADA) {
            throw new IllegalStateException(
                    "Solo se pueden completar citas reservadas.");
        }

        LocalDate hoy = hoy();

        boolean aunNoInicia = cita.getFecha().isAfter(hoy)
                || (cita.getFecha().equals(hoy)
                && cita.getHora().isAfter(ahora()));

        if (aunNoInicia) {
            throw new IllegalStateException(
                    "No se puede completar una cita que aún no ha iniciado.");
        }

        cita.setEstado(EstadoCita.COMPLETADA);
        citaRepository.save(cita);
    }

    private String obtenerMensaje(String clave) {
        return messageSource.getMessage(
                clave,
                null,
                LocaleContextHolder.getLocale());
    }
}
