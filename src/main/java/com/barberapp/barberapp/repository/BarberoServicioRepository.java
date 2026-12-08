package com.barberapp.barberapp.repository;

import com.barberapp.barberapp.domain.Barbero;
import com.barberapp.barberapp.domain.BarberoServicio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BarberoServicioRepository extends JpaRepository<BarberoServicio, Integer> {

    @Query("SELECT bs FROM BarberoServicio bs " +
            "JOIN FETCH bs.servicio " +
            "WHERE bs.barbero.idBarbero = :idBarbero " +
            "ORDER BY bs.servicio.nombre ASC")
    public List<BarberoServicio> buscarPorBarbero(@Param("idBarbero") Integer idBarbero);

    @Query("SELECT bs.barbero FROM BarberoServicio bs " +
            "WHERE bs.servicio.idServicio = :idServicio " +
            "AND bs.barbero.activo = true " +
            "ORDER BY bs.barbero.nombre ASC")
    public List<Barbero> buscarBarberosPorServicio(@Param("idServicio") Integer idServicio);

    public boolean existsByBarberoIdBarberoAndServicioIdServicio(Integer idBarbero, Integer idServicio);
}