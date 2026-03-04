package com.trafic.light.netwest.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.trafic.light.netwest.entity.Direction;
import com.trafic.light.netwest.entity.LightHistoryEntity;
import com.trafic.light.netwest.entity.TrafficLightEntity;
import com.trafic.light.netwest.entity.TrafficLightState;
import com.trafic.light.netwest.service.TrafficService;

import java.util.List;

@RestController
@RequestMapping("/api/traffic")
@RequiredArgsConstructor
public class TrafficController {

    private final TrafficService service;
    

    public TrafficController(TrafficService service) {
		super();
		this.service = service;
	}

	@PostMapping("/intersection/{name}")
    public String create(@PathVariable String name) {
        service.createIntersection(name);
        return "Created";
    }

    @PostMapping("/{name}/change")
    public String change(@PathVariable String name,
                         @RequestParam Direction direction,
                         @RequestParam TrafficLightState state) {

        service.changeLight(name, direction, state);
        return "Updated";
    }

    @GetMapping("/{name}/state")
    public List<TrafficLightEntity> state(@PathVariable String name) {
        return service.getCurrentState(name);
    }

    @GetMapping("/{name}/history")
    public List<LightHistoryEntity> history(@PathVariable String name) {
        return service.getHistory(name);
    }
}