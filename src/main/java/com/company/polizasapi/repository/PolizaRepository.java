/**
 * @author Robert Santiago Santana Ortega
 * @version 1.0.0
 * @since 2026
 */

package com.company.polizasapi.repository;

import com.company.polizasapi.model.Poliza;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PolizaRepository extends JpaRepository<Poliza, Long> {
    List<Poliza> findByTipo(Poliza.TipoPoliza tipo);
    List<Poliza> findByEstado(Poliza.EstadoPoliza estado);
    List<Poliza> findByTipoAndEstado(Poliza.TipoPoliza tipo, Poliza.EstadoPoliza estado);
}