package br.com.vidaplus.sghss.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador simples para interceptar a requisição /favicon.ico
 * e evitar o erro "No static resource favicon.ico".
 */
@RestController
public class FaviconController {

    @RequestMapping("favicon.ico")
    public void favicon() {
        // Este método não precisa retornar nada.
        // Ele apenas evita que o Spring lance exceção ao procurar o favicon.
    }
}
