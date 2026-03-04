package com.trafic.light.netwest.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.trafic.light.netwest.entity.LightHistoryEntity;

import java.util.List;

public interface LightHistoryRepository
        extends JpaRepository<LightHistoryEntity, Long> {

    List<LightHistoryEntity> findByIntersectionNameOrderByTimestampDesc(String name);
}
