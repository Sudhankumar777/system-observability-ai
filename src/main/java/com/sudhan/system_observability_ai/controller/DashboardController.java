package com.sudhan.system_observability_ai.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @GetMapping("/")
    public String index() {
        return "index"; // Serves src/main/resources/templates/index.html
    }
}