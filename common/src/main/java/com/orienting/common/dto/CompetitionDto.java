package com.orienting.common.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CompetitionDto {
    private Integer competitionId;
    @NotBlank(message = "Name is mandatory!")
    private String name;
    @JsonFormat(pattern = "dd-MM-yyyy")
    @Future(message = "Competition date must be in the future!")
    @NotNull(message = "Date is mandatory!")
    private LocalDate date;
    @JsonFormat(pattern = "HH:mm:ss")
    private LocalTime time;
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss")
    @FutureOrPresent(message = "Participation deadline cannot be in the past!")
    @NotNull(message = "Deadline is mandatory!")
    private LocalDateTime deadline;
    private String location;
    private String coordinates;
    private List<CompetitionFileDto> files;
    private Set<UserDto> users;

}