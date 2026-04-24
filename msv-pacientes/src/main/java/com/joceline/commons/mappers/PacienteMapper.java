package com.joceline.commons.mappers;

import com.joceline.commons.dto.PacienteRequest;
import com.joceline.commons.dto.PacienteResponse;
import com.joceline.commons.entities.Paciente;
import com.joceline.commons.enums.EstadoRegistro;
import org.springframework.stereotype.Component;


@Component
public class PacienteMapper {

    public Paciente requestAEntidad(PacienteRequest request){
        if(request == null)return null;

        return  Paciente.builder()
                .nombre(request.nombre())
                .apellidoPaterno(request.apellidoPaterno())
                .apellidoMaterno(request.apellidoMaterno())
                .edad(request.edad())
                .peso(request.peso())
                .estatura(request.estatura())
                .email(request.email())
                .telefono(request.telefono())
                .direccion(request.direccion())
                .estado(EstadoRegistro.ACTIVO)
                .build();
    }

    public Paciente requestAEntidad (PacienteRequest request,String numExpediente, double imc) {
        if(request == null) return null;

        Paciente paciente = this.requestAEntidad(request);
        paciente.setNumExpediente(numExpediente);
        paciente.setImc(paciente.calcularImc());
        return paciente;
    }

    public PacienteResponse entidadAResponse(Paciente entidad){
        if(entidad == null)return null;

        return new PacienteResponse(
                entidad.getId(),
                entidad.nombreCompleto(),
                entidad.getEdad(),
                entidad.getPeso(),
                entidad.getEstatura(),
                entidad.getImc(),
                entidad.getEmail(),
                entidad.getTelefono(),
                entidad.getDireccion(),
                entidad.getNumExpediente()
        );

    }


}
