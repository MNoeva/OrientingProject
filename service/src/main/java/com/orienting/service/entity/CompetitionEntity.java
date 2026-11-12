package com.orienting.service.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "competition")
public class CompetitionEntity {
    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "competition_id")
    private Integer competitionId;
    @Column(name = "name", unique = true, nullable = false)
    private String name;
    @JsonFormat(pattern = "dd-MM-yyyy")
    @Column(name = "date")
    private LocalDate date;
    @Column(name = "time")
    private LocalTime time;
    @Column(name = "location")
    private String location;
    @Column(name = "coordinates")
    private String coordinates;
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss")
    @Column(name = "deadline")
    private LocalDateTime deadline;
    @OneToMany(mappedBy = "competition", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<CompetitionFileEntity> files = new ArrayList<>();

    @ManyToMany(mappedBy = "competitions", fetch = FetchType.EAGER)
    private Set<UserEntity> users = new HashSet<>();

    public void updatePatch(CompetitionEntity competition) {
        if (competition != null) {
            if (competition.getName() != null && !competition.getName().isBlank()) {
                this.name = competition.getName().trim();
            }
            if (competition.getDate() != null) {
                this.date = competition.getDate();
            }
            if (competition.getTime() != null) {
                this.time = competition.getTime();
            }
            if (competition.getDeadline() != null) {
                this.deadline = competition.getDeadline();
            }
            if (competition.getLocation() != null) {
                this.location = competition.getLocation().trim();
            }
            if (competition.getCoordinates() != null) {
                this.coordinates = competition.getCoordinates().trim();
            }
        }
    }

    public void updatePut(CompetitionEntity competition) {
        if (competition != null) {
            this.name = competition.getName();
            this.date = competition.getDate();
            this.time = competition.getTime();
            this.deadline = competition.getDeadline();
            this.location = competition.getLocation();
            this.coordinates = competition.getCoordinates();
        }
    }
}
