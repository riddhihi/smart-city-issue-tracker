package com.smartcity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table (name = "issues")

public class Issue {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	public Long id;
	
	public String title;
	
	@Column(length = 1000)
	public String description;
	
	public String location;
	
	@Enumerated(EnumType.STRING)
	public Category category;
	
	@Enumerated(EnumType.STRING)
	public Status status= Status.OPEN;
	
	public Instant createdAt= Instant.now();
	
	@ManyToOne(optional = false)
	public User reporter;
}
