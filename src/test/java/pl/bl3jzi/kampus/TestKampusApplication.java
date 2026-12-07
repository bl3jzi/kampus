package pl.bl3jzi.kampus;

import org.springframework.boot.SpringApplication;

public class TestKampusApplication {

	public static void main(String[] args) {
		SpringApplication.from(KampusApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
