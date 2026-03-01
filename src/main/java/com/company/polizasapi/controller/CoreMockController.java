/**
 * @author Robert Santiago Santana Ortega
 * @version 1.0.0
 * @since 2026
 */

package com.company.polizasapi.controller;

import com.company.polizasapi.dto.ApiResponse;
import com.company.polizasapi.dto.RiesgoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/core-mock")
public class CoreMockController {

    @PostMapping("/evento")
    public ResponseEntity<ApiResponse<String>> recibirEvento(
            @RequestBody RiesgoDTO.EventoCoreRequest evento) {

        log.info("[CORE-MOCK] Evento='{}' recibido para polizaId={}",
                evento.getEvento(), evento.getPolizaId());

        return ResponseEntity.ok(ApiResponse.ok(
                "Evento '" + evento.getEvento() + "' procesado para póliza " + evento.getPolizaId()
        ));
    }
}