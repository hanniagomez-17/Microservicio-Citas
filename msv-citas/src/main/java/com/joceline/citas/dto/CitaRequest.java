package com.joceline.citas.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CitaRequest(
		
		@NotNull(message = "El ID del paciente es requerido")
		@Positive(message = "El ID del paciente debe ser un número positivo")
		Long idPaciente,
		
		@NotNull(message = "El ID del médico es requerido")
		@Positive(message = "El ID del médico debe ser un número positivo")
		Long idMedico,
		
		@NotNull(message = "La fecha de la cita es requerida")
		@FutureOrPresent(message = "La fecha de la cita debe ser futura")
		@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyy HH:mm")
		LocalDateTime fechaCita,
		
		@NotBlank(message = "Los síntomas son requeridos")
		@Size(min = 20, max = 500, message = "La descripción de los síntomas debe tener entre 20 y 500 caracteres")
		String sintomas,
		
		@Positive(message = "El ID del estado de la cita debe ser positivo")
		Long idEstadoCita
		
) {}
