package com.smartcity;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {
	private final UserRepo repo;
	private final PasswordEncoder encoder;
	
	DataSeeder(UserRepo repo, PasswordEncoder encoder){
		this.repo = repo;
		this.encoder = encoder;
	}
	
	public void run(String... args) {
		add("admin","admin123",Role.ADMIN,null);
		add("electric","officer123",Role.OFFICER,Category.ELECTRICITY);
		add("garbage","officer123",Role.OFFICER,Category.GARBAGE);
		add("citizen","citizen123",Role.CITIZEN,null);
		
	}
	
	private void add(String name, String pw, Role role, Category dept) {
		if(repo.findByUsername(name).isPresent()) return;
		User u = new User();
		u.username = name;
		u.password = encoder.encode(pw);
		u.role = role;
		u.department = dept;
		repo.save(u);
	}

}
