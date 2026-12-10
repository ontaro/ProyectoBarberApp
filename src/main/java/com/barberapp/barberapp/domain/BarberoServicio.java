package com.barberapp.barberapp.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import lombok.Data;

@Data
@Entity
@Table(
        name = "barbero_servicio",
        uniqueConstraints = {
            @UniqueConstraint(
                    name = "UQ_BARBERO_SERVICIO",
                    columnNames = {"id_barbero", "id_servicio"}
            )
        }
)
public class BarberoServicio implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_barbero_servicio")
    private Integer idBarberoServicio;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_barbero", nullable = false)
    private Barbero barbero;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_servicio", nullable = false)
    private Servicio servicio;
}
