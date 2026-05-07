package com.identityengine.engine.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Vite builds use {@code base: '/segment/'}; browsers hitting paths without a trailing slash
 * confuse static resource resolution. Redirect to the canonical URL with {@code /}.
 * <p>
 * Exact {@code /segment/} is forwarded to {@code index.html}: some servlet versions give the
 * resource layer a path that does not fall through to our SPA resolver reliably.
 */
@Controller
public class EmbeddedUiTrailingSlashRedirectController {

    @GetMapping("/developer")
    public String developer() {
        return "redirect:/developer/";
    }

    @GetMapping("/developer/")
    public String developerIndex() {
        return "forward:/developer/index.html";
    }

    @GetMapping("/demo")
    public String demo() {
        return "redirect:/demo/";
    }

    @GetMapping("/demo/")
    public String demoIndex() {
        return "forward:/demo/index.html";
    }

    @GetMapping("/admin")
    public String admin() {
        return "redirect:/admin/";
    }

    @GetMapping("/admin/")
    public String adminIndex() {
        return "forward:/admin/index.html";
    }
}
