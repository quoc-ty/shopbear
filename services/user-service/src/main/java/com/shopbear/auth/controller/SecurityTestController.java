package com.shopbear.auth.controller;


import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.Authenticator;

@RestController
public class SecurityTestController {

    @GetMapping("/test/protected")
    public String protectedEnpoint(Authentication authentication){
    return "Authenticated identity: " + authentication.getPrincipal();
    }
}
