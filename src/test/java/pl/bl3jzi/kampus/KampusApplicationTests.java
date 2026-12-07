package pl.bl3jzi.kampus;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class KampusApplicationTests {

	@Test
	void contextLoads() {
	}

}
