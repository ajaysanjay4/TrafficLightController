package com.trafic.light.netwest.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trafic.light.netwest.entity.IntersectionEntity;

public interface IntersectionRepository
        extends JpaRepository<IntersectionEntity, Long> {

    IntersectionEntity findByName(String name);
}
