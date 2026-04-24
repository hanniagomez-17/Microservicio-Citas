package com.joceline.commons.entities;

import jakarta.persistence.*;
import lombok.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.joceline.commons.enums.EstadoRegistro;

@Entity
@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "PACIENTES")
@Builder
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PACIENTE")
    private Long id;

    @Column(name = "NOMBRE", nullable = false, length = 50)
    private String nombre;

    @Column(name = "APELLIDO_PATERNO", nullable = false, length = 50)
    private String apellidoPaterno;

    @Column(name = "APELLIDO_MATERNO", nullable = false, length = 50)
    private String apellidoMaterno;

    @Column(name = "EDAD", nullable = false)
    private Short edad;

    @Column(name = "PESO", nullable = false)
    private Double peso;

    @Column(name = "ESTATURA", nullable = false)
    private Double estatura;

    @Column(name = "IMC", nullable = false)
    private Double imc;

    @Column(name = "EMAIL", nullable = false, length = 100)
    private String email;

    @Column(name = "NUM_EXPEDIENTE", nullable = false, length = 20)
    private String numExpediente;

    @Column(name = "TELEFONO", nullable = false)
    private String telefono;

    @Column(name = "DIRECCION", nullable = false)
    private String direccion;

    @Column(name = "ESTADO_REGISTRO", nullable = false)
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private EstadoRegistro estado;


    public String nombreCompleto() {
        return String.join(" ",
                nombre,
                apellidoPaterno,
                apellidoMaterno);
    }

    public void actualizar(
            String nombre, String apellidoPaterno, String apellidoMaterno, Short edad,
            double peso, double estatura, String email, String telefono, String direccion) {

        this.nombre = nombre;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.edad = edad;
        this.peso = peso;
        this.estatura = estatura;
        this.imc = this.calcularImc();
        this.email = email;
        this.telefono = telefono;
        this.direccion = direccion;
        this.numExpediente = this.generarNumExpediente();
    }
    
    public double calcularImc() {
    	return this.peso / (this.estatura * this.estatura);
    }
    
    public String generarNumExpediente() {
    	StringBuilder expediente = new StringBuilder();
    	for (char c : this.telefono.toCharArray())
    		expediente.append(c).append("X");
    	
    	return expediente.toString();
    }

}
