package com.example.demo.entity;



import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "resources")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Resource {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResourceType type;
    
    private Integer capacity;
    
    @Column(nullable = false)
    private String location;
    
    @Column(length = 1000)
    private String description;
    
    @Column(nullable = false)
    private Boolean available = true;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResourceStatus status = ResourceStatus.OPERATIONAL;
    
    @ElementCollection
    @CollectionTable(name = "resource_features", joinColumns = @JoinColumn(name = "resource_id"))
    @Column(name = "feature")
    private Set<String> features = new HashSet<>();
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "resource", cascade = CascadeType.ALL)
    private Set<Booking> bookings = new HashSet<>();
    
    public enum ResourceType {
        LECTURE_HALL, LABORATORY, MEETING_ROOM, EQUIPMENT, AUDITORIUM, SPORTS_FACILITY
    }
    
    public enum ResourceStatus {
        OPERATIONAL, MAINTENANCE, OUT_OF_SERVICE, RESERVED
    }
}
