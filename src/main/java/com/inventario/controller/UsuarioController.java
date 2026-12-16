package com.inventario.controller;

import com.inventario.domain.Usuario;
import com.inventario.service.UsuarioService;
import java.security.Principal;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    public UsuarioController(UsuarioService usuarioService,
            MessageSource messageSource) {

        this.usuarioService = usuarioService;
        this.messageSource = messageSource;
    }

    @GetMapping("/listado")
    public String listado(Model model) {

        model.addAttribute("usuarios", usuarioService.getUsuarios());
        model.addAttribute("roles", usuarioService.getRoles());

        return "usuario/listado";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Usuario usuario,
            @RequestParam(name = "passwordNueva", defaultValue = "")
            String passwordNueva,
            RedirectAttributes redirect,
            Locale locale) {

        try {
            usuarioService.save(usuario, passwordNueva);

            redirect.addFlashAttribute("todoOk",
                    mensaje("mensaje.actualizado", locale));

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute("error",
                    mensaje(e.getMessage(), locale));
        }

        return "redirect:/usuario/listado";
    }

    @GetMapping("/modificar/{id}")
    public String modificar(@PathVariable("id") Integer id,
            Model model) {

        model.addAttribute("usuario", usuarioService.getUsuario(id));
        model.addAttribute("roles", usuarioService.getRoles());

        return "usuario/modifica";
    }

    @PostMapping("/estado")
    public String estado(
            @RequestParam("idUsuario") Integer id,
            Principal principal,
            RedirectAttributes redirect,
            Locale locale) {

        try {
            usuarioService.cambiarEstado(id, principal.getName());

            redirect.addFlashAttribute("todoOk",
                    mensaje("mensaje.actualizado", locale));

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute("error",
                    mensaje(e.getMessage(), locale));
        }

        return "redirect:/usuario/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(
            @RequestParam("idUsuario") Integer id,
            Principal principal,
            RedirectAttributes redirect,
            Locale locale) {

        try {
            usuarioService.delete(id, principal.getName());

            redirect.addFlashAttribute("todoOk",
                    mensaje("mensaje.eliminado", locale));

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute("error",
                    mensaje(e.getMessage(), locale));
        }

        return "redirect:/usuario/listado";
    }

    private String mensaje(String llave, Locale locale) {

        return messageSource.getMessage(llave, null, llave, locale);
    }
}