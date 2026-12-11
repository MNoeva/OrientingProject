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
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CompetitionCreateAndUpdateDto {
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

    public CompetitionCreateAndUpdateDto(String name, String date, String time, String deadline, String location, String coordinates) {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");


        this.name = (name != null && !name.isEmpty() ?  name.replaceAll("%20", " ") : null);
        try {
            this.date = (date != null && !date.isEmpty()) ? LocalDate.parse(date, dateFormatter) : null;
            this.time = (time != null && !time.isEmpty()) ? LocalTime.parse(time, timeFormatter) : null;
            this.deadline = (deadline != null && !deadline.isEmpty()) ? LocalDateTime.parse(deadline, dateTimeFormatter) : null;
        }catch (DateTimeParseException e) {
            System.err.println("Invalid formats!");
        }
        this.location = (location != null && !location.isEmpty() ?  location.replaceAll("%20", " ") : null);
        this.coordinates = (coordinates != null && !coordinates.isEmpty()) ? coordinates : null;
    }
}
