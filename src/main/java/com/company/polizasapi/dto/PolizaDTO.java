/**
 * @author Robert Santiago Santana Ortega
 * @version 1.0.0
 * @since 2026
 */

package com.company.polizasapi.dto;

import com.company.polizasapi.model.Poliza;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PolizaDTO {

    @Data
    public static class PolizaResponse {
        private Long id;
        private Poliza.TipoPoliza tipo;
        private Poliza.EstadoPoliza estado;
        private LocalDate fechaInicio;
        private LocalDate fechaFin;
        private BigDecimal canonMensual;
        private BigDecimal prima;
        private Integer mesesVigencia;
        private String nombreTomador;
        private String documentoTomador;
        private String nombreBeneficiario;
        private String documentoBeneficiario;
        private String nombreInmobiliaria;
        private List<RiesgoDTO.RiesgoResponse> riesgos;
    }

    @Data
    public static class AgregarRiesgoRequest {
        @NotBlank(message = "La dirección del inmueble es obligatoria")
        private String direccionInmueble;
        private String ciudadInmueble;
        private String nombreArrendatario;
        private String documentoArrendatario;
        private String nombreArrendador;
        private String documentoArrendador;
    }
}