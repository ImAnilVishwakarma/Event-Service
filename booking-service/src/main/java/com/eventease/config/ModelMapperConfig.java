package com.eventease.config;

import com.eventease.dto.EventRequestDto;
import com.eventease.entity.Event;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {

        ModelMapper modelMapper = new ModelMapper();

        // Never map DTO ID into an existing Entity
        modelMapper.typeMap(EventRequestDto.class, Event.class)
                .addMappings(mapper -> mapper.skip(Event::setId));

        return modelMapper;
    }
}