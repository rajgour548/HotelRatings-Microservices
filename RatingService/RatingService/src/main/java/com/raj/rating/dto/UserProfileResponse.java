package com.raj.rating.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserProfileResponse {
    private UserData data;

    @Getter
    @Setter
    public static class UserData {
        private String userId;
    }
}