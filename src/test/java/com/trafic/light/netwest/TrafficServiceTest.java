package com.trafic.light.netwest;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.boot.test.context.SpringBootTest;

import com.trafic.light.netwest.entity.Direction;
import com.trafic.light.netwest.entity.IntersectionEntity;
import com.trafic.light.netwest.entity.TrafficLightEntity;
import com.trafic.light.netwest.entity.TrafficLightState;
import com.trafic.light.netwest.repository.IntersectionRepository;
import com.trafic.light.netwest.repository.LightHistoryRepository;
import com.trafic.light.netwest.repository.TrafficLightRepository;
import com.trafic.light.netwest.service.TrafficService;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class TrafficServiceTest {

    @Mock
    private IntersectionRepository intersectionRepo;

    @Mock
    private TrafficLightRepository lightRepo;

    @Mock
    private LightHistoryRepository historyRepo;

    @InjectMocks
    private TrafficService service;

    private IntersectionEntity intersection;
    private List<TrafficLightEntity> lights;

    @BeforeEach
    void setup() {
        intersection = IntersectionEntity.builder()
                .id(1L)
                .name("I1")
                .build();

        lights = new ArrayList<>();

        for (Direction d : Direction.values()) {
            lights.add(
                    TrafficLightEntity.builder()
                            .id((long) d.ordinal())
                            .direction(d)
                            .state(TrafficLightState.RED)
                            .intersection(intersection)
                            .build()
            );
        }
    }


    @Test
    void shouldCreateIntersectionWithAllLightsRed() {

        when(intersectionRepo.save(any())).thenReturn(intersection);

        service.createIntersection("I1");

        verify(intersectionRepo, times(1)).save(any());
        verify(lightRepo, times(Direction.values().length)).save(any());
    }


    @Test
    void shouldChangeLightSuccessfully() {

        when(lightRepo.findByIntersection_Name("I1")).thenReturn(lights);

        service.changeLight("I1", Direction.NORTH, TrafficLightState.GREEN);

        TrafficLightEntity northLight = lights.stream()
                .filter(l -> l.getDirection() == Direction.NORTH)
                .findFirst()
                .orElseThrow();

        assertEquals(TrafficLightState.GREEN, northLight.getState());

        verify(historyRepo, times(1)).save(any());
    }


    @Test
    void shouldThrowExceptionWhenAnotherDirectionIsGreen() {

        lights.get(0).setState(TrafficLightState.GREEN); // NORTH already GREEN

        when(lightRepo.findByIntersection_Name("I1")).thenReturn(lights);

        assertThrows(IllegalStateException.class, () ->
                service.changeLight("I1",
                        Direction.SOUTH,
                        TrafficLightState.GREEN));
    }


    @Test
    void shouldSaveHistoryEntry() {

        when(lightRepo.findByIntersection_Name("I1")).thenReturn(lights);

        service.changeLight("I1", Direction.EAST, TrafficLightState.YELLOW);

        verify(historyRepo).save(argThat(history ->
                history.getDirection() == Direction.EAST &&
                history.getState() == TrafficLightState.YELLOW
        ));
    }


    @Test
    void shouldThrowIfDirectionNotFound() {

        when(lightRepo.findByIntersection_Name("I1")).thenReturn(Collections.emptyList());

        assertThrows(NoSuchElementException.class, () ->
                service.changeLight("I1",
                        Direction.NORTH,
                        TrafficLightState.GREEN));
    }
}
