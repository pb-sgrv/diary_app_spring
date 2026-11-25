package ru.study.diary_app_spring.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;

@Entity
@Table(name = "month_places")
@Data
@NoArgsConstructor
public class MonthPlace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String locationText;
    private LocalDate visitDate;
    private String category;
    private String mapUrl;
    private Double latitude;
    private Double longitude;

    @Column(length = 2000)
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "month_entry_id", nullable = false)
    @ToString.Exclude
    private MonthEntry monthEntry;
}
