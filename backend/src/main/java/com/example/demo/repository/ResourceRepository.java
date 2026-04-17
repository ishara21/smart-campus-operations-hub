package com.example.demo.repository;



import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Resource;

@Repository
public interface ResourceRepository extends JpaRepository<Resource, Long> {
    List<Resource> findByType(Resource.ResourceType type);
    List<Resource> findByAvailableTrue();
    List<Resource> findByStatus(Resource.ResourceStatus status);
    
    @Query("SELECT r FROM Resource r WHERE r.available = true AND r.status = 'OPERATIONAL'")
    List<Resource> findAvailableResources();
    
    @Query("SELECT r FROM Resource r WHERE " +
           "LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(r.location) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Resource> searchResources(@Param("keyword") String keyword);
}
