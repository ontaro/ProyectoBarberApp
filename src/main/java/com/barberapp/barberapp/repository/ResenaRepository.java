package com.barberapp.barberapp.repository;

import com.barberapp.barberapp.domain.Resena;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ResenaRepository extends JpaRepository<Resena, Long> {

    public boolean existsByCitaIdCita(Long idCita);

    @Query("SELECT r FROM Resena r " +
            "JOIN FETCH r.cita c " +
            "JOIN FETCH c.cliente " +
            "JOIN FETCH c.servicio " +
            "WHERE c.barbero.idBarbero = :idBarbero " +
            "ORDER BY r.fecha DESC")
    public List<Resena> buscarPorBarbero(@Param("idBarbero") Integer idBarbero);
}