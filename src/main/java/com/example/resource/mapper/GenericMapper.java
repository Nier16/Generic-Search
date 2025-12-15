package com.example.resource.mapper;

import com.example.resource.exception.ConfigurationException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

@Service
public class GenericMapper {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    public <T> T map(Object from, Class<T> to) {
        try {
            return MAPPER.readValue(MAPPER.writeValueAsString(from), to);
        } catch (JsonProcessingException e) {
            throw new ConfigurationException("Object with class %s can't be casted to class %s".formatted(from.getClass().getSimpleName(), to.getSimpleName()), e);
        }
    }
}
