package com.example.spliiter.controllers;

import com.example.spliiter.Config.AppConst;
import com.example.spliiter.Model.User;
import com.example.spliiter.Payloads.UserDTO;
import com.example.spliiter.Payloads.UserResponse;
import com.example.spliiter.Services.MainUserServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class UserController {
    @Autowired
    private MainUserServiceImpl mainUserServiceImpl;

    @PostMapping("/users/{userId}/group/{groupId}")
    public ResponseEntity<String> addUser(@PathVariable Long userId, @PathVariable Long groupId) {
        mainUserServiceImpl.addUserToGroup(userId, groupId);
        return new ResponseEntity<>("User added in group successfully",HttpStatus.OK);
    }

    @GetMapping("/users/{groupId}")
    public ResponseEntity<UserResponse> getUsers(@RequestParam(name = "pageNumber", defaultValue = AppConst.PAGE_NUMBER, required = false) Integer pageNumber,
                                                 @RequestParam(name = "pageSize", defaultValue = AppConst.PAGE_SIZE, required = false) Integer pageSize,
                                                 @RequestParam(name = "sortBy", defaultValue = "userId", required = false) String sortBy,
                                                 @RequestParam(name = "sortOrder", defaultValue = AppConst.SORT_ORDER, required = false) String sortOrder,
                                                 @PathVariable Long groupId) {
        UserResponse userResponse = mainUserServiceImpl.getAllUsers(pageNumber, pageSize, sortBy, sortOrder, groupId);
        return new ResponseEntity<>(userResponse, HttpStatus.OK);
    }

    @DeleteMapping("/users/{userId}/group/{groupId}")
    public ResponseEntity<String> deleteUser(@PathVariable Long userId, @PathVariable Long groupId) {
        mainUserServiceImpl.removeUserFromGroup(userId, groupId);
        return new ResponseEntity<>("User removed from group successfully",HttpStatus.OK);
    }
}
