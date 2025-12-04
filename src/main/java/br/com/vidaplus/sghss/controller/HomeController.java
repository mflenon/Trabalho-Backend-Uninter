package br.com.vidaplus.sghss.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
    @GetMapping("/")
    public String home() {
        return "SGHSS Backend ativo — use /api/v1/patients ou /h2-console";
    }
}
