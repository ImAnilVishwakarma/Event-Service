package com.eventease.repository;

import com.eventease.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    boolean existsByEventCode(String eventCode);
    boolean existsByEventCodeAndIdNot(String eventCode, Long id);
}
