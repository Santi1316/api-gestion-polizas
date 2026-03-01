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
import com.company.polizasapi.model.Riesgo;
import com.company.polizasapi.repository.PolizaRepository;
import com.company.polizasapi.repository.RiesgoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitarios - PolizaService")
class PolizaServiceTest {

    @Mock
    private PolizaRepository polizaRepository;

    @Mock
    private RiesgoRepository riesgoRepository;

    @Mock
    private CoreAdapterService coreAdapter;

    @InjectMocks
    private PolizaService polizaService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(polizaService, "ipc", new BigDecimal("0.03"));
    }

    // ─────────────────────────────────────────────
    // RENOVAR
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("Renovar póliza CANCELADA debe lanzar BusinessException")
    void renovar_polizaCancelada_lanzaExcepcion() {
        Poliza poliza = polizaBuilder(Poliza.TipoPoliza.INDIVIDUAL, Poliza.EstadoPoliza.CANCELADA);
        when(polizaRepository.findById(1L)).thenReturn(Optional.of(poliza));

        assertThatThrownBy(() -> polizaService.renovar(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessage(PolizaConstants.ERR_POLIZA_CANCELADA);
    }

    @Test
    @DisplayName("Renovar póliza ACTIVA aplica IPC correctamente al cánon y prima")
    void renovar_polizaActiva_aplicaIpcCorrectamente() {
        Poliza poliza = polizaBuilder(Poliza.TipoPoliza.INDIVIDUAL, Poliza.EstadoPoliza.ACTIVA);
        poliza.setCanonMensual(new BigDecimal("1000000.00"));
        poliza.setPrima(new BigDecimal("12000000.00"));
        poliza.setMesesVigencia(12);
        when(polizaRepository.findById(1L)).thenReturn(Optional.of(poliza));
        when(polizaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Poliza resultado = polizaService.renovar(1L);

        assertThat(resultado.getCanonMensual()).isEqualByComparingTo("1030000.00");
        assertThat(resultado.getPrima()).isEqualByComparingTo("12360000.00");
        assertThat(resultado.getEstado()).isEqualTo(Poliza.EstadoPoliza.RENOVADA);
    }

    // ─────────────────────────────────────────────
    // CANCELAR
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("Cancelar póliza debe cancelar todos sus riesgos activos en cascada")
    void cancelar_poliza_cancelaRiesgosEnCascada() {
        Poliza poliza = polizaBuilder(Poliza.TipoPoliza.COLECTIVA, Poliza.EstadoPoliza.ACTIVA);
        Riesgo r1 = riesgoBuilder(poliza, Riesgo.EstadoRiesgo.ACTIVO);
        Riesgo r2 = riesgoBuilder(poliza, Riesgo.EstadoRiesgo.ACTIVO);
        poliza.setRiesgos(new ArrayList<>(List.of(r1, r2)));
        when(polizaRepository.findById(1L)).thenReturn(Optional.of(poliza));
        when(polizaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Poliza resultado = polizaService.cancelar(1L);

        assertThat(resultado.getEstado()).isEqualTo(Poliza.EstadoPoliza.CANCELADA);
        assertThat(resultado.getRiesgos())
                .allMatch(r -> r.getEstado() == Riesgo.EstadoRiesgo.CANCELADO);
    }

    @Test
    @DisplayName("Cancelar póliza ya CANCELADA debe lanzar BusinessException")
    void cancelar_polizaYaCancelada_lanzaExcepcion() {
        Poliza poliza = polizaBuilder(Poliza.TipoPoliza.INDIVIDUAL, Poliza.EstadoPoliza.CANCELADA);
        when(polizaRepository.findById(1L)).thenReturn(Optional.of(poliza));

        assertThatThrownBy(() -> polizaService.cancelar(1L))
                .isInstanceOf(BusinessException.class);
    }

    // ─────────────────────────────────────────────
    // AGREGAR RIESGO
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("Agregar riesgo a póliza INDIVIDUAL debe lanzar BusinessException")
    void agregarRiesgo_polizaIndividual_lanzaExcepcion() {
        Poliza poliza = polizaBuilder(Poliza.TipoPoliza.INDIVIDUAL, Poliza.EstadoPoliza.ACTIVA);
        when(polizaRepository.findById(1L)).thenReturn(Optional.of(poliza));

        PolizaDTO.AgregarRiesgoRequest req = new PolizaDTO.AgregarRiesgoRequest();
        req.setDireccionInmueble("Calle 10 # 20-30");

        assertThatThrownBy(() -> polizaService.agregarRiesgo(1L, req))
                .isInstanceOf(BusinessException.class)
                .hasMessage(PolizaConstants.ERR_SOLO_COLECTIVA);
    }

    @Test
    @DisplayName("Agregar riesgo a póliza COLECTIVA ACTIVA debe guardarlo correctamente")
    void agregarRiesgo_polizaColectivaActiva_guardaRiesgo() {
        Poliza poliza = polizaBuilder(Poliza.TipoPoliza.COLECTIVA, Poliza.EstadoPoliza.ACTIVA);
        when(polizaRepository.findById(1L)).thenReturn(Optional.of(poliza));
        when(riesgoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        PolizaDTO.AgregarRiesgoRequest req = new PolizaDTO.AgregarRiesgoRequest();
        req.setDireccionInmueble("Carrera 15 # 90-45");
        req.setCiudadInmueble("Bogotá");

        Riesgo resultado = polizaService.agregarRiesgo(1L, req);

        assertThat(resultado.getDireccionInmueble()).isEqualTo("Carrera 15 # 90-45");
        assertThat(resultado.getEstado()).isEqualTo(Riesgo.EstadoRiesgo.ACTIVO);
        verify(coreAdapter).notificarCambioEstado(1L, PolizaConstants.EVENTO_ACTUALIZACION);
    }

    // ─────────────────────────────────────────────
    // CANCELAR RIESGO
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("Cancelar riesgo ya CANCELADO debe lanzar BusinessException")
    void cancelarRiesgo_riesgoYaCancelado_lanzaExcepcion() {
        Poliza poliza = polizaBuilder(Poliza.TipoPoliza.COLECTIVA, Poliza.EstadoPoliza.ACTIVA);
        Riesgo riesgo = riesgoBuilder(poliza, Riesgo.EstadoRiesgo.CANCELADO);
        when(riesgoRepository.findById(1L)).thenReturn(Optional.of(riesgo));

        assertThatThrownBy(() -> polizaService.cancelarRiesgo(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessage(PolizaConstants.ERR_RIESGO_YA_CANCELADO);
    }

    @Test
    @DisplayName("Buscar póliza inexistente debe lanzar EntityNotFoundException")
    void renovar_polizaInexistente_lanzaEntityNotFound() {
        when(polizaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> polizaService.renovar(99L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    // ─────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────

    private Poliza polizaBuilder(Poliza.TipoPoliza tipo, Poliza.EstadoPoliza estado) {
        return Poliza.builder()
                .id(1L)
                .tipo(tipo)
                .estado(estado)
                .canonMensual(new BigDecimal("1500000.00"))
                .prima(new BigDecimal("18000000.00"))
                .mesesVigencia(12)
                .fechaInicio(LocalDate.now().minusMonths(6))
                .fechaFin(LocalDate.now().plusMonths(6))
                .riesgos(new ArrayList<>())
                .build();
    }

    private Riesgo riesgoBuilder(Poliza poliza, Riesgo.EstadoRiesgo estado) {
        return Riesgo.builder()
                .id(1L)
                .poliza(poliza)
                .direccionInmueble("Calle 123 # 45-67")
                .estado(estado)
                .build();
    }
}