package ru.study.diary_app_spring.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "month_movies")
@Data
@NoArgsConstructor
public class MonthMovie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String externalId; // TMDb id
    private String title;
    private String posterUrl;
    private Integer releaseYear;
    private String director;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "month_entry_id", nullable = false)
    @ToString.Exclude
    private MonthEntry monthEntry;
}
