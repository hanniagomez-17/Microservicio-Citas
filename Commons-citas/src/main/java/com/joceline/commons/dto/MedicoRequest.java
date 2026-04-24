package com.joceline.commons.dto;

import jakarta.validation.constraints.*;

public record MedicoRequest(

        @NotBlank(message = "El nombre es requerido")
        @Size(max = 50, message = "El nombre debe tener máximo 50 caracteres")
        String nombre,

        @NotBlank(message = "El apellido paterno es requerido")
        @Size(max = 50, message = "El apellido paterno debe tener máximo 50 caracteres")
        String apellidoPaterno,

        @NotBlank(message = "El apellido materno es requerido")
        @Size(max = 50, message = "El apellido materno debe tener máximo 50 caracteres")
        String apellidoMaterno,

        @NotNull(message = "La edad es requerida")
        @Min(value = 18, message = "La edad mínima es de 18 años")
        @Max(value = 100, message = "La edad máxima es de 100 años")
        Integer edad,

        @NotBlank(message = "El email es requerido")
        @Size(min = 1, max = 100, message = "El email debe tener entre 1 y 100 caracteres")
        @Email(message = "El email debe tener un formato válido (ejemplo@dominio.com)")
        String email,

        @NotBlank(message = "El teléfono es requerido")
        @Pattern(regexp = "\\d{10}", message = "El teléfono debe contener exactamente 10 dígitos")
        String telefono,

        @NotBlank(message = "La cédula profesional es requerida")
        @Pattern(regexp = "\\d{12}", message = "Debe contener exactamente 12 dígitos")
        String cedulaProfesional,

        @NotNull(message = "La especialidad es requerida")
        Long idEspecialidad

) {}
