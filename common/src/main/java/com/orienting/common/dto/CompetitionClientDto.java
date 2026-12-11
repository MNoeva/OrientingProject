package com.orienting.common.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class CompetitionClientDto {
    private String name;
    private LocalDate date;
    private LocalTime time;
    private LocalDateTime deadline;
    private String location;
    private String coordinates;
    private List<String> filePaths;

    public CompetitionClientDto(String name, String date, String time, String deadline, String location, String coordinates, List<String> filePaths) {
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
        this.filePaths = filePaths;
    }

}
