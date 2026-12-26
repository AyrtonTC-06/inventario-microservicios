package com.ayrton.inventario.inventario;

import org.springframework.boot.SpringApplication;

public class TestInventarioServiceApplication {

	public static void main(String[] args) {
		SpringApplication.from(InventarioServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
