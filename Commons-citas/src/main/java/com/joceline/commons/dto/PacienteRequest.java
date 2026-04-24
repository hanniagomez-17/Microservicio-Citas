package com.joceline.commons.dto;

import jakarta.validation.constraints.*;

public record PacienteRequest(

        @NotBlank(message = "El nombre es requerido")
        @Size(max = 50, message = "El nombre debe tener menos de 50 caracteres")
        String nombre,

        @NotBlank(message = "El apellido paterno es requerido")
        @Size(max = 50, message = "El apellido paterno debe tener menos de 50 caracteres")
        String apellidoPaterno,

        @NotBlank(message = "El apellido materno es requerido")
        @Size(max = 50, message = "El apellido materno debe tener menos de 50 caracteres")
        String apellidoMaterno,

        @NotNull(message = "La edad es requerida")
        @Min(value = 1, message = "La edad debe ser mayor a 1")
        @Max(value = 100, message = "La edad debe estar entre 1 y 100")
        Short edad,

        @NotNull(message = "El peso es requerido")
        @DecimalMin(value = "0.1", message = "El peso debe ser mayor que 0 kg")
        @DecimalMax(value = "200", message = "El peso máximo permitido es de 200 kg")
        double peso,

        @NotNull(message = "La estatura es requerida")
        @DecimalMin(value = "1.0", message = "La estatura debe ser mayor a 1.0 metros")
        @DecimalMax(value = "2.0", message = "La estatura debe ser menor a 2.0 metros")
        double estatura,

        @NotBlank(message = "El email es requerido")
        @Size(min = 1, max = 100, message = "El email debe tener entre 1 y 100 caracteres")
        @Email(message = "El correo debe tener un formato válido: example@example.com")
        String email,

        @NotBlank(message = "El teléfono es requerido")
        @Pattern(regexp = "\\d{10}", message = "El teléfono debe contener exactamente 10 dígitos")
        String telefono,

        @NotBlank(message = "La dirección es requerida")
        @Size(min = 1, max = 150, message = "La dirección debe tener entre 1 y 150 caracteres")
        String direccion

) {}
