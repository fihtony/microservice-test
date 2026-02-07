package ca.tarch.test.service.controller;

import ca.tarch.test.service.dto.AppCheckResponse;
import ca.tarch.test.service.service.AppCheckService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AppCheckController {

    private static final Logger log = LoggerFactory.getLogger(AppCheckController.class);
    private final AppCheckService appCheckService;

    public AppCheckController(AppCheckService appCheckService) {
        this.appCheckService = appCheckService;
    }

    @GetMapping("/check")
    public ResponseEntity<AppCheckResponse> checkUpgrade(
            @RequestParam(required = false) String os,
            @RequestParam(required = false) String platform,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) String app) {

        log.info("Received upgrade check request - os: {}, platform: {}, language: {}, app: {}",
                os, platform, language, app);

        // Intentional issue: os parameter should be validated as integer
        Integer osVersion = null;
        if (os != null) {
            osVersion = Integer.parseInt(os); // May throw NumberFormatException
        }

        AppCheckResponse response = appCheckService.checkUpgrade(
                osVersion, platform, language, app);

        log.info("Upgrade check response: {}", response);

        return ResponseEntity.ok(response);
    }
}
