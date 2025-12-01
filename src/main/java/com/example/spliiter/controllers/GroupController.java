package com.example.spliiter.controllers;

import com.example.spliiter.Config.AppConst;
import com.example.spliiter.Payloads.*;
import com.example.spliiter.Services.GroupService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class GroupController {

    @Autowired
    private GroupService groupService;

    @GetMapping("/groups")
    public ResponseEntity<GroupResponse> findAllGroups(@RequestParam(name = "pageNumber", defaultValue = AppConst.PAGE_NUMBER, required = false) Integer pageNumber,
                                                       @RequestParam(name = "pageSize", defaultValue = AppConst.PAGE_SIZE, required = false) Integer pageSize,
                                                       @RequestParam(name = "sortBy", defaultValue = "groupId", required = false) String sortBy,
                                                       @RequestParam(name = "sortOrder", defaultValue = AppConst.SORT_ORDER, required = false) String sortOrder) {
        GroupResponse response = groupService.getAllGroups(pageNumber, pageSize, sortBy, sortOrder);
        return new ResponseEntity<>(response, HttpStatus.OK);

    }

    @PostMapping("/groups")
    public ResponseEntity<String> createGroup(@Valid @RequestBody GroupDTO groupDTO) {
        groupService.addGroup(groupDTO);
        return new ResponseEntity<>("Group created successfully", HttpStatus.CREATED);
    }

    @DeleteMapping("/groups/{id}")
    public ResponseEntity<String> deleteGroup(@PathVariable Long id) {
        groupService.deleteGroup(id);
        return new ResponseEntity<>("Group deleted successfully", HttpStatus.OK);
    }

    @GetMapping("/groups/{groupId}/transactions")
    public ResponseEntity<List<TransactionDTO>> findAllUsers(@PathVariable Long groupId) {
        List<TransactionDTO> transactionDTOS = groupService.getGroupBalances(groupId);
        return new ResponseEntity<>(transactionDTOS, HttpStatus.OK);
    }
}
