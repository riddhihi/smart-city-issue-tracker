package com.smartcity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	public Long id;
	
	@Column(unique = true, nullable = false)
	public String username;
	
	@JsonIgnore
	@Column(nullable = false)
	public String password;
	
	@Enumerated(EnumType.STRING)
	public Role role = Role.CITIZEN;
	
	@Enumerated(EnumType.STRING)
	public Category department;

}
