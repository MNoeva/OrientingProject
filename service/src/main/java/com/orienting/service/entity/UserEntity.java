package com.orienting.service.entity;

import com.orienting.common.enums.UserRole;
import com.orienting.service.exception.NoExistedException;
import com.orienting.service.util.Messages;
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
@Table(name = "users")
public class UserEntity {
    @Column(name = "user_id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer userId;
    @Column(name = "email")
    private String email;
    @Column(name = "password")
    private String password;
    @Column(name = "first_name")
    private String firstName;
    @Column(name = "last_name")
    private String lastName;
    @Column(name = "ucn")
    private String ucn;
    @Column(name = "phone_number")
    private String phoneNumber;
    @Column(name = "race_group")
    private String raceGroup;
    @Column(name = "role")
    private UserRole role;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "users_competitions",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "comp_id")
    )
    private Set<CompetitionEntity> competitions;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "club_id")
    private ClubEntity club;

    @OneToMany(mappedBy = "user")
    private Set<RefreshTokenEntity> token = new HashSet<>();

    public UserEntity(String email, String password, String firstName, String lastName, String ucn, UserRole role) {
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.ucn = ucn;
        this.role = role;
    }

    public void updateUserPatch(UserEntity newUser) {
        if (newUser != null) {
            if (newUser.getEmail() != null) {
                this.email = newUser.getEmail();
            }
            if (newUser.getPassword() != null) {
                this.password = newUser.getPassword();
            }
            if (newUser.getFirstName() != null) {
                this.firstName = newUser.getFirstName();
            }
            if (newUser.getLastName() != null) {
                this.lastName = newUser.getLastName();
            }
            if (newUser.getUcn() != null) {
                this.ucn = newUser.getUcn();
            }
            if (newUser.getPhoneNumber() != null) {
                this.phoneNumber = newUser.getPhoneNumber();
            }
            if (newUser.getRaceGroup() != null) {
                this.raceGroup = newUser.getRaceGroup();
            }
            if (newUser.getRole() != null) {
                this.role = newUser.getRole();
            }
            if (newUser.getClub() != null && newUser.getClub().getClubId() != null) {
                this.club = newUser.getClub();
            }
        }
    }

    public void updateUserPut(UserEntity newUser) {
        if (newUser != null) {
            this.email = newUser.getEmail();
            this.password = newUser.getPassword();
            this.firstName = newUser.getFirstName();
            this.lastName = newUser.getLastName();
            this.ucn = newUser.getUcn();
            this.phoneNumber = newUser.getPhoneNumber();
            this.raceGroup = newUser.getRaceGroup();
            this.role = newUser.getRole();
            this.club = newUser.getClub();
        }
    }

    public boolean isCoach() {
        return this.role.equals(UserRole.COACH);
    }

    public boolean isCompetitor() {
        return this.role.equals(UserRole.COMPETITOR);
    }

    public void addCompetition(CompetitionEntity competition) {
        this.competitions.add(competition);
    }

    public boolean isRequestedInCompetition(CompetitionEntity competition) {
        return this.competitions.contains(competition);
    }

    public void removeCompetition(CompetitionEntity competition) {
        if (!competitions.contains(competition)) {
            throw new NoExistedException(Messages.USER_NOT_REQUEST_FOR_COMPETITION);
        }
        this.competitions.remove(competition);
    }
}

