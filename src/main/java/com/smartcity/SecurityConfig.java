package com.smartcity;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
	
	@Bean
	  SecurityFilterChain chain(HttpSecurity http) throws Exception {
	    return http.csrf(c -> c.disable())
	      .authorizeHttpRequests(a -> a
	        .requestMatchers("/api/register", "/error").permitAll()
	        .requestMatchers("/api/admin/**").hasRole("ADMIN")
	        .anyRequest().authenticated())
	      .httpBasic(b -> b.authenticationEntryPoint(
	        (req, res, e) -> res.setStatus(401)))
	      .build();
	  }

	@Bean
	PasswordEncoder encoder() {
		return new BCryptPasswordEncoder();
	}
	
	@Bean
	  UserDetailsService users(UserRepo repo) {
	    return name -> repo.findByUsername(name)
	      .map(u -> org.springframework.security.core.userdetails.User
	        .withUsername(u.username)
	        .password(u.password)
	        .roles(u.role.name())
	        .build())
	      .orElseThrow(() -> new UsernameNotFoundException(name));
	  }
}
	


