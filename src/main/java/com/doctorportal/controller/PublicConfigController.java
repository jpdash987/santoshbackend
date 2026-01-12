package com.doctorportal.controller;

import com.doctorportal.dto.PublicConfigDto;
import com.doctorportal.service.PublicConfigService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public")
@CrossOrigin(origins = "http://localhost:5173")
public class PublicConfigController {

    private final PublicConfigService publicConfigService;

    public PublicConfigController(PublicConfigService publicConfigService) {
        this.publicConfigService = publicConfigService;
    }

    @GetMapping("/config")
    public ResponseEntity<PublicConfigDto> getConfig(HttpServletRequest request,
                                                     @RequestHeader(value = "Host", required = false) String hostOverride) {
        String host = (hostOverride != null && !hostOverride.isBlank())
                ? hostOverride
                : request.getServerName();
        return ResponseEntity.ok(publicConfigService.loadConfigByHost(host));
    }
}