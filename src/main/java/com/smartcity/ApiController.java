package com.smartcity;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ApiController {

	record Signup(@NotBlank String username, @Size(min =8) String password) {}
	record NewIssue(@NotBlank @Size(max=200) String title,
			@Size(max = 1000) String description,
			@NotBlank String location,
			@NotNull Category category) {}
	
	record StatusChange(@NotNull Status status) {}
	record RoleChange(@NotNull Role role, Category department) {}
	
	private final UserRepo users;
	private final IssueRepo issues;
	private final PasswordEncoder encoder;
	
	ApiController(UserRepo users, IssueRepo issues, PasswordEncoder encoder ){
		this.users = users;
		this.issues=issues;
		this.encoder = encoder;
	}
	
	private User current(Principal p) {
		return users.findByUsername(p.getName()) . orElseThrow();
	}
	
	@PostMapping("/register")
	User register(@Valid @RequestBody Signup s) {
		if(users.findByUsername(s.username()).isPresent())
				throw new ResponseStatusException(HttpStatus.CONFLICT,"Username taken");
		User u = new User();
		u.username= s.username();
		u.password = encoder.encode(s.password());
		return users.save(u);
	}
	
	@GetMapping("/me")
	User me(Principal p) {
		return current(p);
	}
	
	@GetMapping("/issues")
	List<Issue> list(Principal p){
		User u =current(p);
		return switch(u.role) {
		case ADMIN -> issues.findAllByOrderByCreatedAtDesc();
		case OFFICER -> issues.findByCategoryOrderByCreatedAtDesc(u.department);
		case CITIZEN -> issues.findByReporterOrderByCreatedAtDesc(u);
		};
	}
	
	@PostMapping("/issues")
	Issue create(@Valid @RequestBody NewIssue n, Principal p) {
		Issue i= new Issue();
		i.title = n.title();
		i.description = n.description();
		i.location = n.location();
		i.category = n.category();
		i.reporter= current(p);
		return issues.save(i);
		
	}
	
	@PatchMapping("/issues/{id}")
	Issue update(@PathVariable Long id, @Valid @RequestBody StatusChange c, Principal p) {
		User u = current(p);
		Issue i = issues.findById(id)
				.orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND));
		boolean allowed = u.role == Role.ADMIN
				|| (u.role == Role.OFFICER && u.department == i.category);
		if(!allowed) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
		i.status = c.status();
		return issues.save(i);
	}
	
	@GetMapping("/admin/users")
	List<User> allUsers(){
		return users.findAll();
	}
	
	@PatchMapping("/admin/users/{id}")
	User setRole(@PathVariable Long id, @Valid @RequestBody RoleChange c ) {
	if(c.role() == Role.OFFICER && c.department() == null)
		throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Officer needs a department");
	
	User u = users.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	u.role = c.role();
	u.department = c.role() == Role.OFFICER ? c.department() : null;
	return users.save(u);
	}

}

