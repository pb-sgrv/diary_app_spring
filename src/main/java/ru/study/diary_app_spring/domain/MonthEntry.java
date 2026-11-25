package ru.study.diary_app_spring.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.Instant;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "month_entries",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "month"})
)
@Data
@NoArgsConstructor
public class MonthEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private YearMonth month;

    @Column(length = 5000)
    private String thoughts;

    private Integer moodRating; // 1–10 (опционально)

    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    private UserAccount user;

    @OneToMany(mappedBy = "monthEntry", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MonthMovie> movies = new ArrayList<>();

    @OneToMany(mappedBy = "monthEntry", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MonthSeries> series = new ArrayList<>();

    @OneToMany(mappedBy = "monthEntry", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MonthSong> songs = new ArrayList<>();

    @OneToMany(mappedBy = "monthEntry", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MonthBook> books = new ArrayList<>();

    @OneToMany(mappedBy = "monthEntry", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MonthGame> games = new ArrayList<>();

    @OneToMany(mappedBy = "monthEntry", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MonthPhoto> photos = new ArrayList<>();

    @OneToMany(mappedBy = "monthEntry", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MonthPlace> places = new ArrayList<>();
}
