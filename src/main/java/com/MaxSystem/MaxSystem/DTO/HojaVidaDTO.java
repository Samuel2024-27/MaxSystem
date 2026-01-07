package com.MaxSystem.MaxSystem.DTO;

import com.MaxSystem.MaxSystem.Entidad.Inventario;

import java.util.List;

public record HojaVidaDTO(
        EstacionDTO estacion,
        List<Inventario> dispositivos // aquí pueden ser DTOs de inventario; uso Object para ser flexible


) {}
