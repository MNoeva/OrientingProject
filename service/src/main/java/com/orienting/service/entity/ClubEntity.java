package com.orienting.service.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "clubs")
public class ClubEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "club_id")
    private Integer clubId;
    @Column(name = "club_name", unique = true, nullable = false)
    private String clubName;
    @Column(name = "city")
    private String city;
    @OneToMany(mappedBy = "club")
    private Set<UserEntity> users = new HashSet<>();

    public void updateClub(ClubEntity club) {
        if (club != null) {
            if (club.getClubName() != null) {
                this.clubName = club.getClubName().trim();
            }
            if (club.getCity() != null) {
                this.city = club.getCity().trim();
            }
        }
    }
}
