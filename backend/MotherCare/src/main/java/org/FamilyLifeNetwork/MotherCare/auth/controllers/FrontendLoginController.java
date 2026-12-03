package org.FamilyLifeNetwork.MotherCare.auth.controllers;

import java.net.URI;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FrontendLoginController {

    private final URI motherUrl;
    private final URI adminUrl;

    FrontendLoginController (@Value("${mothercare.auth.post-login-url}") URI motherUrl,
                             @Value("${mothercare.auth.admin-url}") URI adminUrl)
    {
        this.motherUrl = motherUrl;
        this.adminUrl = adminUrl;
    }

    @GetMapping("/auth/start/mother")
    ResponseEntity<Void> mother() {
        return ResponseEntity.status(HttpStatus.FOUND).location(motherUrl).build();
    }

    @GetMapping("/auth/start/admin")
    ResponseEntity<Void> admin() {
        return ResponseEntity.status(HttpStatus.FOUND).location(adminUrl).build();
    }

}
