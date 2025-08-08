package com.example.gestionformation;

import com.example.gestionformation.entity.Admin;
import com.example.gestionformation.entity.Role;
import com.example.gestionformation.repository.AdminRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;


@SpringBootApplication
@RequiredArgsConstructor
public class GestionformationApplication {

	private final PasswordEncoder passwordEncoder;
	private final AdminRepo AdminRepo;

	public static void main(String[] args) {
		SpringApplication.run(GestionformationApplication.class, args);

	}



	@Bean
	CommandLineRunner run(AdminRepo adminRepo,
						  PasswordEncoder passwordEncoder) {
		return args -> {
			if (adminRepo.findByRole(Role.ADMIN).isPresent())
				return;
			Admin admin = new Admin("admin@example.com", passwordEncoder.encode("password"));
			AdminRepo.save(admin);
		};
	}



}
