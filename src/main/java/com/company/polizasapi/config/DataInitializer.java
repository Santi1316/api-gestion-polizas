/**
 * @author Robert Santiago Santana Ortega
 * @version 1.0.0
 * @since 2026
 */

package com.company.polizasapi.config;

import com.company.polizasapi.model.Poliza;
import com.company.polizasapi.model.Riesgo;
import com.company.polizasapi.repository.PolizaRepository;
import com.company.polizasapi.repository.RiesgoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final PolizaRepository polizaRepository;
    private final RiesgoRepository riesgoRepository;

    @Override
    public void run(String... args) {

        // Póliza INDIVIDUAL activa con 1 riesgo
        Poliza individual = polizaRepository.save(Poliza.builder()
                .tipo(Poliza.TipoPoliza.INDIVIDUAL)
                .estado(Poliza.EstadoPoliza.ACTIVA)
                .fechaInicio(LocalDate.now().minusMonths(6))
                .fechaFin(LocalDate.now().plusMonths(6))
                .canonMensual(new BigDecimal("1500000.00"))
                .prima(new BigDecimal("18000000.00"))
                .mesesVigencia(12)
                .nombreTomador("Carlos Rodríguez")
                .documentoTomador("1098765432")
                .nombreBeneficiario("María García")
                .documentoBeneficiario("52345678")
                .build());

        riesgoRepository.save(Riesgo.builder()
                .poliza(individual)
                .direccionInmueble("Calle 123 # 45-67 Apto 301")
                .ciudadInmueble("Bogotá")
                .nombreArrendatario("Carlos Rodríguez")
                .documentoArrendatario("1098765432")
                .nombreArrendador("María García")
                .documentoArrendador("52345678")
                .estado(Riesgo.EstadoRiesgo.ACTIVO)
                .build());

        // Póliza COLECTIVA activa con 2 riesgos
        Poliza colectiva = polizaRepository.save(Poliza.builder()
                .tipo(Poliza.TipoPoliza.COLECTIVA)
                .estado(Poliza.EstadoPoliza.ACTIVA)
                .fechaInicio(LocalDate.now().minusMonths(3))
                .fechaFin(LocalDate.now().plusMonths(9))
                .canonMensual(new BigDecimal("2000000.00"))
                .prima(new BigDecimal("24000000.00"))
                .mesesVigencia(12)
                .nombreInmobiliaria("Inmobiliaria Bogotá Premium S.A.S.")
                .build());

        riesgoRepository.save(Riesgo.builder()
                .poliza(colectiva)
                .direccionInmueble("Carrera 15 # 90-45")
                .ciudadInmueble("Bogotá")
                .nombreArrendatario("Juan Pérez")
                .documentoArrendatario("80123456")
                .nombreArrendador("Inversiones Torres Ltda.")
                .documentoArrendador("900123456")
                .estado(Riesgo.EstadoRiesgo.ACTIVO)
                .build());

        riesgoRepository.save(Riesgo.builder()
                .poliza(colectiva)
                .direccionInmueble("Calle 80 # 22-15 Local 5")
                .ciudadInmueble("Bogotá")
                .nombreArrendatario("Ana Martínez")
                .documentoArrendatario("53987654")
                .nombreArrendador("Pedro Gómez")
                .documentoArrendador("19876543")
                .estado(Riesgo.EstadoRiesgo.ACTIVO)
                .build());

        // Póliza CANCELADA para probar validaciones
        polizaRepository.save(Poliza.builder()
                .tipo(Poliza.TipoPoliza.COLECTIVA)
                .estado(Poliza.EstadoPoliza.CANCELADA)
                .fechaInicio(LocalDate.now().minusMonths(12))
                .fechaFin(LocalDate.now().minusMonths(6))
                .canonMensual(new BigDecimal("1800000.00"))
                .prima(new BigDecimal("10800000.00"))
                .mesesVigencia(6)
                .nombreInmobiliaria("Administración Copropiedades Norte")
                .build());

        log.info("Datos de prueba cargados: {} pólizas, {} riesgos",
                polizaRepository.count(), riesgoRepository.count());
    }
}