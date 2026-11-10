package com.orienting.common.dto;

import lombok.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CompetitionFileDto {
    private Integer fileId;

    private String fileName;
    private String contentType;
}
