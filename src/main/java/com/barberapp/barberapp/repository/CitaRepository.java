package com.barberapp.barberapp.repository;

import com.barberapp.barberapp.domain.Cita;
import com.barberapp.barberapp.domain.EstadoCita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {

    @Query("SELECT c.hora FROM Cita c " +
            "WHERE c.barbero.idBarbero = :idBarbero " +
            "AND c.fecha = :fecha " +
            "AND c.estado <> com.barberapp.barberapp.domain.EstadoCita.CANCELADA")
    public List<LocalTime> horasOcupadas(@Param("idBarbero") Integer idBarbero,
            @Param("fecha") LocalDate fecha);

    @Query("SELECT c FROM Cita c " +
            "JOIN FETCH c.servicio " +
            "JOIN FETCH c.barbero " +
            "WHERE c.cliente.correo = :correo " +
            "AND (c.fecha > :fecha OR (c.fecha = :fecha AND c.hora > :hora)) " +
            "AND c.estado <> com.barberapp.barberapp.domain.EstadoCita.CANCELADA " +
            "ORDER BY c.fecha ASC, c.hora ASC")
    public List<Cita> buscarCitasFuturas(
            @Param("correo") String correo,
            @Param("fecha") LocalDate fecha,
            @Param("hora") LocalTime hora
    );

    @Query("SELECT c FROM Cita c " +
            "JOIN FETCH c.servicio " +
            "JOIN FETCH c.barbero " +
            "WHERE c.cliente.correo = :correo " +
            "AND c.estado = :estado " +
            "ORDER BY c.fecha DESC, c.hora DESC")
    public List<Cita> buscarPorClienteYEstado(
            @Param("correo") String correo,
            @Param("estado") EstadoCita estado
    );

    @Query("SELECT c FROM Cita c " +
            "JOIN FETCH c.cliente " +
            "JOIN FETCH c.servicio " +
            "JOIN FETCH c.barbero " +
            "WHERE (:fecha IS NULL OR c.fecha = :fecha) " +
            "AND (:idBarbero IS NULL OR c.barbero.idBarbero = :idBarbero) " +
            "AND (:estado IS NULL OR c.estado = :estado) " +
            "ORDER BY c.fecha DESC, c.hora DESC")
    public List<Cita> buscarConFiltros(
            @Param("fecha") LocalDate fecha,
            @Param("idBarbero") Integer idBarbero,
            @Param("estado") EstadoCita estado
    );

    @Query("SELECT c FROM Cita c " +
            "JOIN FETCH c.cliente " +
            "JOIN FETCH c.servicio " +
            "WHERE c.barbero.idBarbero = :idBarbero " +
            "AND c.fecha = :fecha " +
            "AND c.estado <> com.barberapp.barberapp.domain.EstadoCita.CANCELADA " +
            "ORDER BY c.hora ASC")
    public List<Cita> buscarAgendaBarbero(
            @Param("idBarbero") Integer idBarbero,
            @Param("fecha") LocalDate fecha
    );

    @Query("SELECT c FROM Cita c " +
            "JOIN FETCH c.cliente " +
            "JOIN FETCH c.servicio " +
            "WHERE c.barbero.idBarbero = :idBarbero " +
            "AND c.estado <> com.barberapp.barberapp.domain.EstadoCita.CANCELADA " +
            "ORDER BY c.fecha ASC, c.hora ASC")
    public List<Cita> buscarPorBarbero(@Param("idBarbero") Integer idBarbero);
}