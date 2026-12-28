package com.juanamaris.inmobiliaria.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Para que Railway sepa que el portal arrancó (no muestra ningún dato). */
@RestController
public class SaludController {
    @GetMapping("/salud")
    public String salud() { return "ok"; }
}
