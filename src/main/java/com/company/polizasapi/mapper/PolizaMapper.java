/**
 * @author Robert Santiago Santana Ortega
 * @version 1.0.0
 * @since 2026
 */

package com.company.polizasapi.mapper;

import com.company.polizasapi.dto.PolizaDTO;
import com.company.polizasapi.dto.RiesgoDTO;
import com.company.polizasapi.model.Poliza;
import com.company.polizasapi.model.Riesgo;
import org.springframework.stereotype.Component;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PolizaMapper {

    public PolizaDTO.PolizaResponse toResponse(Poliza p) {
        PolizaDTO.PolizaResponse dto = new PolizaDTO.PolizaResponse();
        dto.setId(p.getId());
        dto.setTipo(p.getTipo());
        dto.setEstado(p.getEstado());
        dto.setFechaInicio(p.getFechaInicio());
        dto.setFechaFin(p.getFechaFin());
        dto.setCanonMensual(p.getCanonMensual());
        dto.setPrima(p.getPrima());
        dto.setMesesVigencia(p.getMesesVigencia());
        dto.setNombreTomador(p.getNombreTomador());
        dto.setDocumentoTomador(p.getDocumentoTomador());
        dto.setNombreBeneficiario(p.getNombreBeneficiario());
        dto.setDocumentoBeneficiario(p.getDocumentoBeneficiario());
        dto.setNombreInmobiliaria(p.getNombreInmobiliaria());
        dto.setRiesgos(p.getRiesgos() == null ? Collections.emptyList()
                : p.getRiesgos().stream().map(this::toRiesgoResponse).collect(Collectors.toList()));
        return dto;
    }

    public RiesgoDTO.RiesgoResponse toRiesgoResponse(Riesgo r) {
        RiesgoDTO.RiesgoResponse dto = new RiesgoDTO.RiesgoResponse();
        dto.setId(r.getId());
        dto.setPolizaId(r.getPoliza().getId());
        dto.setDireccionInmueble(r.getDireccionInmueble());
        dto.setCiudadInmueble(r.getCiudadInmueble());
        dto.setNombreArrendatario(r.getNombreArrendatario());
        dto.setDocumentoArrendatario(r.getDocumentoArrendatario());
        dto.setNombreArrendador(r.getNombreArrendador());
        dto.setDocumentoArrendador(r.getDocumentoArrendador());
        dto.setEstado(r.getEstado());
        return dto;
    }

    public List<PolizaDTO.PolizaResponse> toResponseList(List<Poliza> list) {
        return list.stream().map(this::toResponse).collect(Collectors.toList());
    }
}