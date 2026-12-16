package com.orienting.service.configuration;

import com.orienting.common.dto.CompetitorsAndCoachesDto;
import com.orienting.common.dto.UserCreationDto;
import com.orienting.common.dto.UserDto;
import com.orienting.common.dto.UsersWithRequestedCompetitionsDto;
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
        modelMapper.createTypeMap(UserEntity.class, CompetitorsAndCoachesDto.class).addMapping(src -> src.getClub().getCity(), CompetitorsAndCoachesDto::setCity);
        modelMapper.createTypeMap(UserEntity.class, UsersWithRequestedCompetitionsDto.class).addMapping(src -> src.getClub().getCity(), UsersWithRequestedCompetitionsDto::setCity);

        configureUserCreationMapping(modelMapper);
        return modelMapper;
    }

    private void configureUserCreationMapping(ModelMapper modelMapper) {
        modelMapper.typeMap(UserCreationDto.class, UserEntity.class)
                .addMappings(mapper -> mapper.skip(UserEntity::setUserId));
    }
}
