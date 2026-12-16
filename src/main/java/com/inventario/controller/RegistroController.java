package com.inventario.controller;

import com.inventario.domain.Usuario;
import com.inventario.service.UsuarioService;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/registro")
public class RegistroController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    public RegistroController(UsuarioService usuarioService,
            MessageSource messageSource) {

        this.usuarioService = usuarioService;
        this.messageSource = messageSource;
    }

    @GetMapping
    public String registro() {

        return "registro";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Usuario usuario,
            @RequestParam("password") String password,
            RedirectAttributes redirect,
            Locale locale) {

        try {

            usuarioService.registrar(usuario, password);

            return "redirect:/login?registrado";

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute("error",
                    messageSource.getMessage(
                            e.getMessage(), null, e.getMessage(), locale));

            return "redirect:/registro";
        }
    }
}