package com.example.spliiter.Services;

import com.example.spliiter.Model.User;
import com.example.spliiter.Payloads.UserDTO;
import com.example.spliiter.Payloads.UserResponse;
import jakarta.validation.Valid;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MainUserService{
    void addUserToGroup(Long userId, Long groupId);


    UserResponse getAllUsers(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder, Long groupId);

    void removeUserFromGroup(Long userId, Long groupId);
}
