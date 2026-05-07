package com.identityengine.engine.controllers;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Entry point when UI is served from the same origin as the API (Docker / single-host deploy).
 */
@Profile("docker")
@Controller
public class RootRedirectController {

    @GetMapping("/")
    public String root() {
        return "redirect:/developer/";
    }
}
