package com.joceline.citas.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.joceline.commons.dto.DatosMedico;
import com.joceline.commons.dto.DatosPaciente;

public record CitaResponse(
		
		Long id,
		DatosPaciente paciente,
		DatosMedico medico,
		@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyy HH:mm")
		LocalDateTime fechaCita,
		String sintomas,
		String estadoCita

) {}
