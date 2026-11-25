package ru.study.diary_app_spring.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RootController {

    @GetMapping("/login")
    public String login() {
        return "redirect:/public_html/login.html";
    }

    @GetMapping("/main-page")
    public String dashboard() {
        return "redirect:/auth_html/main-page.html";
    }
}