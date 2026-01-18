package com.sc.smartcontrol.controller;

import com.sc.smartcontrol.service.DeviceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private final DeviceService service;

    public DeviceController(DeviceService service) {
        this.service = service;
    }

    @PostMapping("/{id}/state")
    public ResponseEntity<String> updateState(@PathVariable String id, @RequestParam boolean active) {
        service.setDeviceState(id, active);
        return ResponseEntity.ok("Command sent for: " + id);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Boolean> getState(@PathVariable String id) {
        return ResponseEntity.ok(service.getDeviceState(id));
    }
}