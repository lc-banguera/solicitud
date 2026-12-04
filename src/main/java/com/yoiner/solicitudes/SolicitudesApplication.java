package com.yoiner.solicitudes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class SolicitudesApplication {

	public static void main(String[] args) {
		// Los servidores en la nube corren en UTC; las fechas deben verse en hora de Colombia.
		String zona = System.getenv().getOrDefault("APP_TIMEZONE", "America/Bogota");
		TimeZone.setDefault(TimeZone.getTimeZone(zona));
		SpringApplication.run(SolicitudesApplication.class, args);
	}

}
