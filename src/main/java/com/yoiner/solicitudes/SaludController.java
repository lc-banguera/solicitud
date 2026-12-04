package com.yoiner.solicitudes;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Ruta liviana (sin base de datos) para que la plataforma compruebe que la app responde. */
@RestController
public class SaludController {
    @GetMapping("/salud")
    public String salud() { return "ok"; }
}
