package com.ayrton.inventario.producto;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest(properties = "eureka.client.enabled=false")
@Import(TestcontainersConfiguration.class)
class ProductoServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
