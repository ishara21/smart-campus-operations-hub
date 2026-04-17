package com.example.demo.dto;



import java.time.LocalDateTime;
import java.util.Set;

import com.example.demo.entity.Resource;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResourceDTO {
    private Long id;
    
    @NotBlank(message = "Name is required")
    private String name;
    
    @NotNull(message = "Type is required")
    private Resource.ResourceType type;
    
    private Integer capacity;
    
    @NotBlank(message = "Location is required")
    private String location;
    
    private String description;
    private Boolean available;
    private Resource.ResourceStatus status;
    private Set<String> features;
    private String imageUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}