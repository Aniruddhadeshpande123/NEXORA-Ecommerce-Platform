package com.nexora.gateway.controller;

import jakarta.servlet.http.HttpServletRequest;

import com.nexora.gateway.service.GatewayRoutingService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GatewayController {

    private final GatewayRoutingService routingService;

    public GatewayController(
            GatewayRoutingService routingService) {

        this.routingService = routingService;
    }

    @RequestMapping("/api/**")
    public ResponseEntity<byte[]> forward(
            HttpServletRequest request) {

        return routingService.forward(request);
    }
}
