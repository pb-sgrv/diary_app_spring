package ru.study.diary_app_spring.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "month_series")
@Data
@NoArgsConstructor
public class MonthSeries {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String externalId;
    private String title;
    private String posterUrl;
    private String creator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "month_entry_id", nullable = false)
    @ToString.Exclude
    private MonthEntry monthEntry;

}
