/**
 * @author Robert Santiago Santana Ortega
 * @version 1.0.0
 * @since 2026
 */

package com.company.polizasapi.dto;

import com.company.polizasapi.model.Riesgo;
import lombok.Data;

public class RiesgoDTO {

    @Data
    public static class RiesgoResponse {
        private Long id;
        private Long polizaId;
        private String direccionInmueble;
        private String ciudadInmueble;
        private String nombreArrendatario;
        private String documentoArrendatario;
        private String nombreArrendador;
        private String documentoArrendador;
        private Riesgo.EstadoRiesgo estado;
    }

    @Data
    public static class EventoCoreRequest {
        private String evento;
        private Long polizaId;
    }
}