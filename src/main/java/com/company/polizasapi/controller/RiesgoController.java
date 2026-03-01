/**
 * @author Robert Santiago Santana Ortega
 * @version 1.0.0
 * @since 2026
 */

package com.company.polizasapi.controller;

import com.company.polizasapi.config.PolizaMapper;
import com.company.polizasapi.dto.ApiResponse;
import com.company.polizasapi.dto.RiesgoDTO;
import com.company.polizasapi.service.PolizaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/riesgos")
@RequiredArgsConstructor
public class RiesgoController {

    private final PolizaService polizaService;
    private final PolizaMapper  mapper;

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<ApiResponse<RiesgoDTO.RiesgoResponse>> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(
                ApiResponse.ok("Riesgo cancelado exitosamente",
                        mapper.toRiesgoResponse(polizaService.cancelarRiesgo(id)))
        );
    }
}