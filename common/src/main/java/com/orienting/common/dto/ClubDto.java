package com.orienting.common.dto;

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

    public ClubDto(String clubName, String city) {
        this.clubName = (clubName != null && !clubName.isEmpty() ?  clubName.replaceAll("%20", " ") : null);
        this.city = (city != null && !city.isEmpty() ?  city.replaceAll("%20", " ") : null);
    }
}
