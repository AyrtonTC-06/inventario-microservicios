package com.ayrton.inventario.movimiento;

import org.springframework.boot.SpringApplication;

public class TestMovimientoServiceApplication {

	public static void main(String[] args) {
		SpringApplication.from(MovimientoServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
