package com.forestapp.finalapp.web;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@Profile("final")
public class FinalSpaController {

  @GetMapping({
    "/",
    "/login",
    "/dashboard/**",
    "/forests/**",
    "/requests/**",
    "/review-requests/**",
    "/marking/**",
    "/marking-scheduler/**",
    "/exploitation/**",
    "/exploitation-monitoring/**",
    "/sumal/**",
    "/sumal-verification/**",
    "/alerts/**",
    "/inspections/**",
    "/statistics",
    "/chat",
    "/admin/**"
  })
  public String forwardSpaRoutes() {
    return "forward:/index.html";
  }
}
