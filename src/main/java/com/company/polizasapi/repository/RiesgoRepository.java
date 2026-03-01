/**
 * @author Robert Santiago Santana Ortega
 * @version 1.0.0
 * @since 2026
 */

package com.company.polizasapi.repository;

import com.company.polizasapi.model.Riesgo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RiesgoRepository extends JpaRepository<Riesgo, Long> {
    List<Riesgo> findByPolizaId(Long polizaId);
    long countByPolizaIdAndEstado(Long polizaId, Riesgo.EstadoRiesgo estado);
}