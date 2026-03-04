package com.trafic.light.netwest.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trafic.light.netwest.entity.Direction;
import com.trafic.light.netwest.entity.IntersectionEntity;
import com.trafic.light.netwest.entity.LightHistoryEntity;
import com.trafic.light.netwest.entity.TrafficLightEntity;
import com.trafic.light.netwest.entity.TrafficLightState;
import com.trafic.light.netwest.repository.IntersectionRepository;
import com.trafic.light.netwest.repository.LightHistoryRepository;
import com.trafic.light.netwest.repository.TrafficLightRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TrafficService {

    private final IntersectionRepository intersectionRepo;
    private final TrafficLightRepository lightRepo;
    private final LightHistoryRepository historyRepo;

    @Transactional
    public void createIntersection(String name) {

        IntersectionEntity intersection =
                IntersectionEntity.builder()
                        .name(name)
                        .build();

        intersection = intersectionRepo.save(intersection);

        for (Direction direction : Direction.values()) {
            TrafficLightEntity light = TrafficLightEntity.builder()
                    .direction(direction)
                    .state(TrafficLightState.RED)
                    .intersection(intersection)
                    .build();

            lightRepo.save(light);
        }
    }

    @Transactional
    public void changeLight(String intersectionName,
                            Direction direction,
                            TrafficLightState newState) {

        List<TrafficLightEntity> lights =
                lightRepo.findByIntersection_Name(intersectionName);

        if (newState == TrafficLightState.GREEN) {
            for (TrafficLightEntity light : lights) {
                if (light.getState() == TrafficLightState.GREEN &&
                        light.getDirection() != direction) {
                    throw new IllegalStateException(
                            "Conflict: Another direction already GREEN");
                }
            }
        }

        TrafficLightEntity target = lights.stream()
                .filter(l -> l.getDirection() == direction)
                .findFirst()
                .orElseThrow();

        target.setState(newState);
        lightRepo.save(target);

        historyRepo.save(
                LightHistoryEntity.builder()
                        .intersectionName(intersectionName)
                        .direction(direction)
                        .state(newState)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    public List<TrafficLightEntity> getCurrentState(String name) {
        return lightRepo.findByIntersection_Name(name);
    }

    public List<LightHistoryEntity> getHistory(String name) {
        return historyRepo.findByIntersectionNameOrderByTimestampDesc(name);
    }
}
