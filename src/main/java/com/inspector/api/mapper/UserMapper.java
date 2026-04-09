package com.inspector.api.mapper;

import com.inspector.api.dto.response.AuthResponse;
import com.inspector.domain.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface UserMapper {
    /** Maps User domain entity to UserDto response. */
    @Mapping(target = "role", expression = "java(user.getRole().name())")
    AuthResponse.UserDto toDto(User user);
}
