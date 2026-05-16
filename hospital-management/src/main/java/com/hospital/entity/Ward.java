package com.hospital.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "wards")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Ward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ward_number", nullable = false, unique = true)
    private String wardNumber;

    @Column(nullable = false)
    private String name;

    private String type;

    @Column(name = "total_beds")
    private Integer totalBeds;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @OneToMany(mappedBy = "ward", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Bed> beds = new ArrayList<>();

    @Column(name = "is_active")
    private boolean active = true;

    public long getAvailableBedCount() {
        return beds.stream()
                .filter(b -> b.getStatus() == com.hospital.enums.BedStatus.AVAILABLE)
                .count();
    }
}
