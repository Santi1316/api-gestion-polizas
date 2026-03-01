/**
 * @author Robert Santiago Santana Ortega
 * @version 1.0.0
 * @since 2026
 */
package com.company.polizasapi.service;

import com.company.polizasapi.adapter.CoreAdapterService;
import com.company.polizasapi.config.PolizaConstants;
import com.company.polizasapi.dto.PolizaDTO;
import com.company.polizasapi.exception.BusinessException;
import com.company.polizasapi.model.Poliza;
import com.company.polizasapi.model.Poliza.EstadoPoliza;
import com.company.polizasapi.model.Poliza.TipoPoliza;
import com.company.polizasapi.model.Riesgo;
import com.company.polizasapi.repository.PolizaRepository;
import com.company.polizasapi.repository.RiesgoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PolizaService {

    private final PolizaRepository polizaRepository;
    private final RiesgoRepository riesgoRepository;
    private final CoreAdapterService coreAdapter;

    @Value("${app.ipc:0.03}")
    private BigDecimal ipc;

    @Transactional(readOnly = true)
    public List<Poliza> listar(String tipo, String estado) {
        TipoPoliza t     = parseTipo(tipo);
        EstadoPoliza e   = parseEstado(estado);
        if (t != null && e != null) return polizaRepository.findByTipoAndEstado(t, e);
        if (t != null)              return polizaRepository.findByTipo(t);
        if (e != null)              return polizaRepository.findByEstado(e);
        return polizaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Riesgo> listarRiesgos(Long polizaId) {
        buscarPolizaOFallar(polizaId);
        return riesgoRepository.findByPolizaId(polizaId);
    }

    /**
     * La renovación aplica el IPC vigente sobre el cánon mensual.
     * Se recalcula la prima como: nuevoCanon x mesesVigencia.
     * Decisión de diseño: el IPC es configurable en application.yml
     * para no requerir redespliegue ante cambios regulatorios.
     *
     * @author Robert Santiago Santana Ortega
     */
    @Transactional
    public Poliza renovar(Long polizaId) {
        Poliza poliza = buscarPolizaOFallar(polizaId);

        if (poliza.getEstado() == EstadoPoliza.CANCELADA)
            throw new BusinessException(PolizaConstants.ERR_POLIZA_CANCELADA);

        BigDecimal factor     = BigDecimal.ONE.add(ipc);
        BigDecimal nuevoCanon = poliza.getCanonMensual().multiply(factor).setScale(2, RoundingMode.HALF_UP);
        BigDecimal nuevaPrima = nuevoCanon.multiply(BigDecimal.valueOf(poliza.getMesesVigencia())).setScale(2, RoundingMode.HALF_UP);

        poliza.setCanonMensual(nuevoCanon);
        poliza.setPrima(nuevaPrima);
        poliza.setEstado(EstadoPoliza.RENOVADA);
        poliza.setFechaInicio(poliza.getFechaFin());
        poliza.setFechaFin(poliza.getFechaFin().plusMonths(poliza.getMesesVigencia()));

        Poliza guardada = polizaRepository.save(poliza);
        coreAdapter.notificarCambioEstado(polizaId, PolizaConstants.EVENTO_RENOVACION);
        return guardada;
    }

    /**
     * La cancelación en cascada garantiza consistencia del negocio:
     * no pueden existir riesgos activos sobre una póliza cancelada.
     * Se maneja en una sola transacción para garantizar atomicidad.
     *
     * @author Robert Santiago Santana Ortega
     */
    @Transactional
    public Poliza cancelar(Long polizaId) {
        Poliza poliza = buscarPolizaOFallar(polizaId);

        if (poliza.getEstado() == EstadoPoliza.CANCELADA)
            throw new BusinessException("La póliza ya está CANCELADA.");

        poliza.setEstado(EstadoPoliza.CANCELADA);
        poliza.getRiesgos().stream()
                .filter(r -> r.getEstado() == Riesgo.EstadoRiesgo.ACTIVO)
                .forEach(r -> r.setEstado(Riesgo.EstadoRiesgo.CANCELADO));

        Poliza guardada = polizaRepository.save(poliza);
        coreAdapter.notificarCambioEstado(polizaId, PolizaConstants.EVENTO_CANCELACION);
        return guardada;
    }

    @Transactional
    public Riesgo agregarRiesgo(Long polizaId, PolizaDTO.AgregarRiesgoRequest req) {
        Poliza poliza = buscarPolizaOFallar(polizaId);

        if (poliza.getTipo() == TipoPoliza.INDIVIDUAL)
            throw new BusinessException(PolizaConstants.ERR_SOLO_COLECTIVA);

        long riesgosActivos = poliza.getRiesgos().stream()
                .filter(r -> r.getEstado() == Riesgo.EstadoRiesgo.ACTIVO)
                .count();
        if (riesgosActivos >= 1 && poliza.getTipo() == TipoPoliza.INDIVIDUAL)
            throw new BusinessException(PolizaConstants.ERR_INDIVIDUAL_MAX_RIESGO);

        if (poliza.getEstado() == EstadoPoliza.CANCELADA)
            throw new BusinessException(PolizaConstants.ERR_POLIZA_CANCELADA);

        Riesgo riesgo = Riesgo.builder()
                .poliza(poliza)
                .direccionInmueble(req.getDireccionInmueble())
                .ciudadInmueble(req.getCiudadInmueble())
                .nombreArrendatario(req.getNombreArrendatario())
                .documentoArrendatario(req.getDocumentoArrendatario())
                .nombreArrendador(req.getNombreArrendador())
                .documentoArrendador(req.getDocumentoArrendador())
                .estado(Riesgo.EstadoRiesgo.ACTIVO)
                .build();

        Riesgo guardado = riesgoRepository.save(riesgo);
        coreAdapter.notificarCambioEstado(polizaId, PolizaConstants.EVENTO_ACTUALIZACION);
        return guardado;
    }

    @Transactional
    public Riesgo cancelarRiesgo(Long riesgoId) {
        Riesgo riesgo = riesgoRepository.findById(riesgoId)
                .orElseThrow(() -> new EntityNotFoundException("Riesgo no encontrado id: " + riesgoId));

        if (riesgo.getEstado() == Riesgo.EstadoRiesgo.CANCELADO)
            throw new BusinessException(PolizaConstants.ERR_RIESGO_YA_CANCELADO);

        if (riesgo.getPoliza().getTipo() == TipoPoliza.INDIVIDUAL)
            throw new BusinessException(PolizaConstants.ERR_RIESGO_INDIVIDUAL);

        riesgo.setEstado(Riesgo.EstadoRiesgo.CANCELADO);
        Riesgo guardado = riesgoRepository.save(riesgo);
        coreAdapter.notificarCambioEstado(riesgo.getPoliza().getId(), PolizaConstants.EVENTO_ACTUALIZACION);
        return guardado;
    }

    private Poliza buscarPolizaOFallar(Long id) {
        return polizaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Póliza no encontrada id: " + id));
    }

    private TipoPoliza parseTipo(String tipo) {
        if (tipo == null || tipo.isBlank()) return null;
        try { return TipoPoliza.valueOf(tipo.toUpperCase()); }
        catch (IllegalArgumentException e) {
            throw new BusinessException("Tipo inválido: " + tipo + ". Valores: INDIVIDUAL, COLECTIVA");
        }
    }

    private EstadoPoliza parseEstado(String estado) {
        if (estado == null || estado.isBlank()) return null;
        try { return EstadoPoliza.valueOf(estado.toUpperCase()); }
        catch (IllegalArgumentException e) {
            throw new BusinessException("Estado inválido: " + estado + ". Valores: ACTIVA, RENOVADA, CANCELADA");
        }
    }
}