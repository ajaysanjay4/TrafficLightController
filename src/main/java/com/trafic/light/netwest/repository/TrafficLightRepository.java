package com.trafic.light.netwest.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trafic.light.netwest.entity.TrafficLightEntity;

public interface TrafficLightRepository
        extends JpaRepository<TrafficLightEntity, Long> {

    List<TrafficLightEntity> findByIntersection_Name(String name);
}