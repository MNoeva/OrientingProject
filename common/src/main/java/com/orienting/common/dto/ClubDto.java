package com.orienting.common.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ClubDto {
    private Integer clubId;
    private String clubName;
    private String city;
    private Set<UserDto> users;
}
