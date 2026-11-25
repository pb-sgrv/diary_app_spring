package ru.study.diary_app_spring.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "month_books")
@Data
@NoArgsConstructor
public class MonthBook {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String externalId;
    private String title;
    private String author;
    private String coverUrl;
    private Integer pages;
    private String publisher;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "month_entry_id", nullable = false)
    @ToString.Exclude
    private MonthEntry monthEntry;
}
