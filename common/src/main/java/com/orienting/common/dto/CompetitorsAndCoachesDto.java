package com.orienting.common.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CompetitorsAndCoachesDto {
    private Integer userId;
    private String firstName;
    private String lastName;
    private String group;
    private String clubName;
    private String city;
}
