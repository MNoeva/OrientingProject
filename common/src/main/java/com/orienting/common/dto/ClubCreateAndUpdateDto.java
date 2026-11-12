package com.orienting.common.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ClubCreateAndUpdateDto {
    @NotBlank(message = "Club name is mandatory!")
    private String clubName;
    @NotBlank(message = "Club city is mandatory!")
    private String city;
}
