package com.mindfire.bankingapi.controller;

import com.mindfire.bankingapi.service.GreetingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    private final GreetingService greetingService;

    public HelloController(GreetingService greetingService) {
        this.greetingService = greetingService;
    }

    @GetMapping("/hello")
    public String sayHello() {
        return "Hello from Banking API";
    }

    @GetMapping("/welcome")
    public String welcome() {
        return greetingService.getWelcomeMessage();
    }
    @GetMapping("/bank-info")
    public String bankInfo() {
        return greetingService.getBankInfo();
    }
}
