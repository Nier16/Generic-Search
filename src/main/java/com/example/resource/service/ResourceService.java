package com.example.resource.service;

import com.example.resource.entity.Resource;
import com.example.resource.exception.ResourceException;
import com.example.resource.repository.ResourceRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@AllArgsConstructor
@Service
public class ResourceService {
    private ResourceRepository resourceRepository;

    public Optional<Resource> getById(String name) {
        return this.resourceRepository.findById(name);
    }

    public Resource findById(String id) throws ResourceException.ResourceNotFound {
        return this.getById(id)
                .orElseThrow(() -> new ResourceException.ResourceNotFound(id));
    }


}
