package com.orienting.service.configuration;

import com.orienting.common.dto.ClubDto;
import com.orienting.common.dto.UserDto;
import com.orienting.service.entity.ClubEntity;
import com.orienting.service.entity.UserEntity;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperBean {
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.createTypeMap(UserEntity.class, UserDto.class).addMapping(src -> src.getClub().getCity(), UserDto::setCity);
        return modelMapper;
    }
}
