package com.forestapp.finalapp.controller;

import com.forestapp.assignment2.dto.SimulationControlRequest;
import com.forestapp.assignment2.dto.SimulationStatusResponse;
import com.forestapp.finalapp.service.FinalRequestSimulationService;
import com.forestapp.enums.UserRole;
import com.forestapp.exception.ForbiddenOperationException;
import com.forestapp.security.SecurityUtils;
import javax.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/simulation/requests")
@Profile("final")
public class FinalSimulationController {

    private final FinalRequestSimulationService simulationService;

    public FinalSimulationController(FinalRequestSimulationService simulationService) {
        this.simulationService = simulationService;
    }

    @PostMapping("/start")
    public SimulationStatusResponse start(@Valid @RequestBody SimulationControlRequest request) {
        requireAuthority("Only authority users can start the fake request generator.");
        return simulationService.start(request);
    }

    @PostMapping("/stop")
    public SimulationStatusResponse stop() {
        requireAuthority("Only authority users can stop the fake request generator.");
        return simulationService.stop();
    }

    @GetMapping("/status")
    public SimulationStatusResponse status() {
        SecurityUtils.currentUser();
        return simulationService.status();
    }

    private void requireAuthority(String message) {
        if (SecurityUtils.currentRole() != UserRole.AUTHORITY) {
            throw new ForbiddenOperationException(message);
        }
    }
}
