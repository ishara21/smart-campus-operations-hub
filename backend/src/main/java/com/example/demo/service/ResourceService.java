package com.example.demo.service;



import com.example.demo.dto.ResourceDTO;
import com.example.demo.entity.Resource;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.ResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResourceService {
    
    private final ResourceRepository resourceRepository;
    
    @Transactional(readOnly = true)
    public List<ResourceDTO> getAllResources() {
        return resourceRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public ResourceDTO getResourceById(Long id) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));
        return convertToDTO(resource);
    }
    
    @Transactional(readOnly = true)
    public List<ResourceDTO> getAvailableResources() {
        return resourceRepository.findAvailableResources().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<ResourceDTO> searchResources(String keyword) {
        return resourceRepository.searchResources(keyword).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public ResourceDTO createResource(ResourceDTO resourceDTO) {
        Resource resource = Resource.builder()
                .name(resourceDTO.getName())
                .type(resourceDTO.getType())
                .capacity(resourceDTO.getCapacity())
                .location(resourceDTO.getLocation())
                .description(resourceDTO.getDescription())
                .available(resourceDTO.getAvailable() != null ? resourceDTO.getAvailable() : true)
                .status(resourceDTO.getStatus() != null ? resourceDTO.getStatus() : Resource.ResourceStatus.OPERATIONAL)
                .features(resourceDTO.getFeatures())
                .imageUrl(resourceDTO.getImageUrl())
                .build();
        
        Resource savedResource = resourceRepository.save(resource);
        return convertToDTO(savedResource);
    }
    
    @Transactional
    public ResourceDTO updateResource(Long id, ResourceDTO resourceDTO) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));
        
        resource.setName(resourceDTO.getName());
        resource.setType(resourceDTO.getType());
        resource.setCapacity(resourceDTO.getCapacity());
        resource.setLocation(resourceDTO.getLocation());
        resource.setDescription(resourceDTO.getDescription());
        resource.setAvailable(resourceDTO.getAvailable());
        resource.setStatus(resourceDTO.getStatus());
        resource.setFeatures(resourceDTO.getFeatures());
        resource.setImageUrl(resourceDTO.getImageUrl());
        
        Resource updatedResource = resourceRepository.save(resource);
        return convertToDTO(updatedResource);
    }
    
    @Transactional
    public void deleteResource(Long id) {
        if (!resourceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Resource not found with id: " + id);
        }
        resourceRepository.deleteById(id);
    }
    
    private ResourceDTO convertToDTO(Resource resource) {
        return ResourceDTO.builder()
                .id(resource.getId())
                .name(resource.getName())
                .type(resource.getType())
                .capacity(resource.getCapacity())
                .location(resource.getLocation())
                .description(resource.getDescription())
                .available(resource.getAvailable())
                .status(resource.getStatus())
                .features(resource.getFeatures())
                .imageUrl(resource.getImageUrl())
                .createdAt(resource.getCreatedAt())
                .updatedAt(resource.getUpdatedAt())
                .build();
    }
}
