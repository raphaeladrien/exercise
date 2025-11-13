package com.atomicfailure.exercise.repository;

import com.atomicfailure.exercise.entity.PropertyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PropertyRepository extends JpaRepository<PropertyEntity, Long> {
    Optional<PropertyEntity> findByExternalId(String externalId);
}
