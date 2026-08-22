package com.saas.support.controller;

import com.saas.support.model.SupportRequest;
import com.saas.support.model.SupportResponse;
import com.saas.support.service.SupportAgentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/support")
public class SupportController {

    private final SupportAgentService supportService;

    public SupportController(SupportAgentService supportService) {
        this.supportService = supportService;
    }

    @PostMapping("/chat")
    public ResponseEntity<SupportResponse> handleMessage(@RequestBody SupportRequest request) {
        if (request.message() == null || request.message().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(supportService.process(request.message()));
    }
}
