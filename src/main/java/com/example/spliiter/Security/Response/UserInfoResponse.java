package com.example.spliiter.Security.Response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserInfoResponse {
    private Long id;
    private String username;
    private String jwtToken;


    public UserInfoResponse(Long userId, String username) {
        this.username = username;
        this.id = userId;
    }
}
