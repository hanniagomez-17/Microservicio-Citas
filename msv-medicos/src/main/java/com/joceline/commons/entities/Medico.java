package com.joceline.commons.entities;

import com.joceline.commons.enums.DisponibilidadMedico;
import com.joceline.commons.enums.EspecialidadMedico;
import com.joceline.commons.enums.EstadoRegistro;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "MEDICOS")
@Builder
public class Medico {

    @Id
    @Column(name = "ID_MEDICO", nullable = false)
    @Digits(integer = 10, fraction = 10)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "NOMBRE", nullable = false, length = 50)
    private String nombre;

    @Column(name = "APELLIDO_PATERNO", nullable = false, length = 50)
    private String apellidoPaterno;

    @Column(name = "APELLIDO_MATERNO", nullable = false, length = 50)
    private String apellidoMaterno;

    @Column(name = "EDAD", nullable = false)
    private Integer edad;

    @Column(name = "EMAIL", length = 100, nullable = false)
    private String email;

    @Column(name = "TELEFONO", nullable = false, length = 10)
    private String telefono;

    @Column(name = "CEDULA_PROFESIONAL", length = 12, nullable = false)
    private String cedulaProfesional;

    @Column(name = "ESPECIALIDAD", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private EspecialidadMedico especialidad;

    @Column(name = "DISPONIBILIDAD", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private DisponibilidadMedico disponibilidad;

    @Column(name = "ESTADO_REGISTRO", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private EstadoRegistro estado;

    public String nombreCompleto(){
        return String.join(" ",
                nombre,
                apellidoPaterno,
                apellidoMaterno);
    }
    

    public void actualizar(String nombre, String apellidoPaterno,
                           String apellidoMaterno, Integer edad,
                           String email, String telefono, String cedulaProfesional,
                           EspecialidadMedico especialidad) {

        this.nombre = nombre;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.edad = edad;
        this.email = email;
        this.telefono = telefono;
        this.cedulaProfesional = cedulaProfesional;
        this.especialidad = especialidad;
    }
    
    public void eliminar() {
    		this.estado = EstadoRegistro.ELIMINADO;
    }
}
