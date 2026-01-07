package com.MaxSystem.MaxSystem.Controlador;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.stereotype.Controller;

    @Controller
    public class ViewController {

        @GetMapping("/admin")
        public String admin() {
            return "admin"; // admin.html en templates
        }

        @GetMapping("/usuario")
        public String usuario() {
            return "usuario";
        }

        @GetMapping("/")
        public String root() {
            return "redirect:/login";
        }

        @GetMapping("/login")
        public String login() {
            return "login";
        }

    }

