package com.company.polizasapi.config;

/**
 * Constantes globales del dominio de pólizas.
 * Centralizar estas constantes evita magic strings dispersos en el código.
 *
 * @author Robert Santiago Santana Ortega
 */
public final class PolizaConstants {

    private PolizaConstants() {
        // Clase de utilidad, no instanciable
    }

    // Eventos del CORE
    public static final String EVENTO_RENOVACION   = "RENOVACION";
    public static final String EVENTO_CANCELACION  = "CANCELACION";
    public static final String EVENTO_ACTUALIZACION = "ACTUALIZACION";

    // Mensajes de error de negocio
    public static final String ERR_POLIZA_CANCELADA      = "No se puede operar sobre una póliza en estado CANCELADA.";
    public static final String ERR_SOLO_COLECTIVA        = "Solo las pólizas COLECTIVAS permiten agregar riesgos.";
    public static final String ERR_RIESGO_YA_CANCELADO   = "El riesgo ya se encuentra en estado CANCELADO.";
    public static final String ERR_RIESGO_INDIVIDUAL     = "Para cancelar este riesgo, cancele la póliza directamente.";
    public static final String ERR_INDIVIDUAL_MAX_RIESGO = "Una póliza INDIVIDUAL solo puede tener 1 riesgo activo.";
}