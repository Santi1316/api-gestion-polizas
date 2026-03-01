/**
 * @author Robert Santiago Santana Ortega
 * @version 1.0.0
 * @since 2026
 */

package com.company.polizasapi.adapter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CoreAdapterService {

    public void notificarCambioEstado(Long polizaId, String tipoEvento) {
        log.info("[CORE-ADAPTER] Enviando evento '{}' al CORE. polizaId={}", tipoEvento, polizaId);
        // Aquí iría la llamada real al webservice WebLogic
        log.info("[CORE-ADAPTER] Evento '{}' enviado correctamente (mock)", tipoEvento);
    }
}