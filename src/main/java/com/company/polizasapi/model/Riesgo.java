/**
 * @author Robert Santiago Santana Ortega
 * @version 1.0.0
 * @since 2026
 */

package com.company.polizasapi.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "riesgos")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@ToString(exclude = "poliza")
public class Riesgo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poliza_id", nullable = false)
    private Poliza poliza;

    @Column(nullable = false)
    private String direccionInmueble;

    private String ciudadInmueble;
    private String nombreArrendatario;
    private String documentoArrendatario;
    private String nombreArrendador;
    private String documentoArrendador;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoRiesgo estado;

    public enum EstadoRiesgo {
        ACTIVO, CANCELADO
    }
}