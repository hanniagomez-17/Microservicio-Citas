package com.joceline.auth.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@Getter @Setter
@NoArgsConstructor
@Table(name = "ROLES_OAUTH")
public class Rol {
	
	
		@Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "ID_ROL")
	    private Long id;

	    @Column(name = "NOMBRE", nullable = false, length = 15, unique = true)
	    private String nombre;

}
