package github.devops.course.api.modules.users;

import github.devops.course.api.modules.users.dto.UserProfileDto;

public record UserCredentials(UserProfileDto profile, String passwordHash) {}
