package dev.techsphere.db.rotation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class FailoverDbRotationApplication {

	public static void main(String[] args) {
		SpringApplication.run(FailoverDbRotationApplication.class, args);
	}

}
