package com.meditrack.platform.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String home() { return "login"; }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/appointments")
    public String appointments() { return "appointments"; }

    @GetMapping("/triage")
    public String triage() { return "triage"; }

    @GetMapping("/records")
    public String records() { return "records"; }

    @GetMapping("/lab")
    public String lab() { return "lab"; }

    @GetMapping("/pharmacy")
    public String pharmacy() { return "pharmacy"; }

    @GetMapping("/billing")
    public String billing() { return "billing"; }

    @GetMapping("/audit")
    public String audit() { return "audit"; }

    @GetMapping("/print")
    public String print() { return "print"; }
}
