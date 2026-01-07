package com.planotech.plano.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import com.planotech.plano.dto.Event;

@Component
public interface EventRepository extends JpaRepository<Event, Integer>{

}
