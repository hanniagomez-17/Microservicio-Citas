package com.joceline.commons.mappers;

import com.joceline.commons.dto.MedicoRequest;
import com.joceline.commons.dto.MedicoResponse;
import com.joceline.commons.entities.Medico;
import com.joceline.commons.enums.DisponibilidadMedico;
import com.joceline.commons.enums.EspecialidadMedico;
import com.joceline.commons.enums.EstadoRegistro;
import org.springframework.stereotype.Component;

@Component
public class MedicoMapper {

    public Medico requestAEntidad(MedicoRequest request) {

        if(request ==null)return null;

        return Medico.builder()
                .nombre(request.nombre())
                .apellidoPaterno(request.apellidoPaterno())
                .apellidoMaterno(request.apellidoMaterno())
                .edad(request.edad())
                .email(request.email())
                .telefono(request.telefono())
                .cedulaProfesional(request.cedulaProfesional())
                .estado(EstadoRegistro.ACTIVO)
                .build();
    }

    public Medico requestAEntidad(MedicoRequest request, DisponibilidadMedico disponibilidad, EspecialidadMedico especialidad) {
        if(request ==null)return null;

        Medico medico = this.requestAEntidad(request);
                medico.setDisponibilidad(disponibilidad);
                medico.setEspecialidad(especialidad);
                return medico;
    }


    public MedicoResponse entidadAResponse(Medico entidad) {
        if(entidad ==null)return null;

        return new MedicoResponse(
                entidad.getId(),
                entidad.nombreCompleto(),
                entidad.getEdad(),
                entidad.getEmail(),
                entidad.getTelefono(),
                entidad.getCedulaProfesional(),
                entidad.getEspecialidad().getDescripcion(),
                entidad.getDisponibilidad().getDescripcion()
        );
    }


}
