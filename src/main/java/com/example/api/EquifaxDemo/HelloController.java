package com.example.api.EquifaxDemo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/")
    public String home() {
        return "Hola Mundo";
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hola Mundo";
    }
}


