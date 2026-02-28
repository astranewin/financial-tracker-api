package astranewin.dev.financemanagement.users;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapping {
    @Mapping(target = "id", ignore = true)
    UserEntity toEntity(SaveUserRequest user);
    UserResponse toResponse(UserEntity userEntity);
    void updateEntityFromRequest(SaveUserRequest request,
                                 @MappingTarget UserEntity userEntity);
    UpdateUserResponse toUpdateResponse(Long id, String username, String email);
}
