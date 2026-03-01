/**
 * @author Robert Santiago Santana Ortega
 * @version 1.0.0
 * @since 2026
 */

package com.company.polizasapi.controller;

import com.company.polizasapi.config.PolizaMapper;
import com.company.polizasapi.dto.ApiResponse;
import com.company.polizasapi.dto.PolizaDTO;
import com.company.polizasapi.dto.RiesgoDTO;
import com.company.polizasapi.service.PolizaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/polizas")
@RequiredArgsConstructor
public class PolizaController {

    private final PolizaService polizaService;
    private final PolizaMapper  mapper;

    @GetMapping
    public ResponseEntity<ApiResponse<List<PolizaDTO.PolizaResponse>>> listar(
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String estado) {
        return ResponseEntity.ok(ApiResponse.ok(mapper.toResponseList(polizaService.listar(tipo, estado))));
    }

    @GetMapping("/{id}/riesgos")
    public ResponseEntity<ApiResponse<List<RiesgoDTO.RiesgoResponse>>> listarRiesgos(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(
                polizaService.listarRiesgos(id).stream().map(mapper::toRiesgoResponse).toList()
        ));
    }

    @PostMapping("/{id}/renovar")
    public ResponseEntity<ApiResponse<PolizaDTO.PolizaResponse>> renovar(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Póliza renovada", mapper.toResponse(polizaService.renovar(id))));
    }

    @PostMapping("/{id}/cancelar")
    public ResponseEntity<ApiResponse<PolizaDTO.PolizaResponse>> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Póliza cancelada", mapper.toResponse(polizaService.cancelar(id))));
    }

    @PostMapping("/{id}/riesgos")
    public ResponseEntity<ApiResponse<RiesgoDTO.RiesgoResponse>> agregarRiesgo(
            @PathVariable Long id,
            @Valid @RequestBody PolizaDTO.AgregarRiesgoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Riesgo agregado", mapper.toRiesgoResponse(polizaService.agregarRiesgo(id, request))));
    }
}