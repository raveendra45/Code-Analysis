package com.inspector.api.mapper;

import com.inspector.api.dto.response.AuthResponse;
import com.inspector.domain.model.User;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-06T16:49:38+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.6 (Oracle Corporation)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public AuthResponse.UserDto toDto(User user) {
        if ( user == null ) {
            return null;
        }

        AuthResponse.UserDto.UserDtoBuilder userDto = AuthResponse.UserDto.builder();

        userDto.id( user.getId() );
        userDto.email( user.getEmail() );
        userDto.firstName( user.getFirstName() );
        userDto.lastName( user.getLastName() );

        userDto.role( user.getRole().name() );

        return userDto.build();
    }
}
