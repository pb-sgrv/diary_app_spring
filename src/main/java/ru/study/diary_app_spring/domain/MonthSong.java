package ru.study.diary_app_spring.domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "month_songs")
@Data
@NoArgsConstructor
public class MonthSong {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String externalId;
    private String title;
    private String artist;
    private String coverUrl;
    private String album;
    private String previewUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "month_entry_id", nullable = false)
    @ToString.Exclude
    private MonthEntry monthEntry;
}
