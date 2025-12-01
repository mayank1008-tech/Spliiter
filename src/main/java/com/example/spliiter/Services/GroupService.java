package com.example.spliiter.Services;

import com.example.spliiter.Payloads.GroupDTO;
import com.example.spliiter.Payloads.GroupResponse;
import com.example.spliiter.Payloads.TransactionDTO;

import java.util.List;

public interface GroupService {
    GroupResponse getAllGroups(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    void addGroup(GroupDTO groupDTO);

    void deleteGroup(Long id);

    List<TransactionDTO> getGroupBalances(Long groupId);
}
