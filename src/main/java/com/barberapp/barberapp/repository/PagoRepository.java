package com.barberapp.barberapp.repository;

import com.barberapp.barberapp.domain.Pago;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Long> {

    public Optional<Pago> findByCitaIdCita(Long idCita);

    @Query("SELECT p FROM Pago p " +
            "JOIN FETCH p.cita c " +
            "JOIN FETCH c.cliente " +
            "JOIN FETCH c.servicio " +
            "JOIN FETCH c.barbero " +
            "ORDER BY p.fechaPago DESC")
    public List<Pago> listarTodos();
}