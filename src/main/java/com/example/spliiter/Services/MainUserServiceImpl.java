package com.example.spliiter.Services;

import com.example.spliiter.Exceptions.APIexception;
import com.example.spliiter.Exceptions.ResourceNotFound;
import com.example.spliiter.Model.Group;
import com.example.spliiter.Model.User;
import com.example.spliiter.Payloads.UserDTO;
import com.example.spliiter.Payloads.UserResponse;
import com.example.spliiter.Repositories.GroupRepository;
import com.example.spliiter.Repositories.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MainUserServiceImpl implements MainUserService {
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private GroupRepository groupRepository;

    @Override
    public void addUserToGroup(Long userId, Long groupId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFound("Group ","Group Id",groupId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFound("User", "User Id", userId));
        if (group.getUsers().contains(user)) {
            throw new APIexception("User is already in this group");
        }
        group.getUsers().add(user);
        groupRepository.save(group);
    }

    @Override
    public UserResponse getAllUsers(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder, Long groupId) {
        if (!groupRepository.existsById(groupId)) {
            throw new ResourceNotFound("Group", "Group Id", groupId);
        }

        Sort sorted = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNumber, pageSize,sorted);
        Page<User> userPage = userRepository.findUsersByGroupId(groupId, pageable);
        List<User> users = userPage.getContent();

        List<UserDTO> userDTOS = users.stream()
                .map(user -> modelMapper.map(user, UserDTO.class))
                .toList();
        UserResponse userResponse = new UserResponse();
        userResponse.setContent(userDTOS);
        userResponse.setPageNumber(pageNumber);
        userResponse.setPageSize(pageSize);
        userResponse.setTotalPages(userPage.getTotalPages());
        userResponse.setTotalElements(userPage.getTotalElements());
        userResponse.setLastPage(userPage.isLast());
        return userResponse;
    }

    @Override
    public void removeUserFromGroup(Long userId, Long groupId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFound("Group ","Group Id",groupId));

        User payer = groupRepository.findUserByGroupIdAndUserId(groupId, userId)
                .orElseThrow(() -> new APIexception("User with ID " + userId + " is not a member of this group."));
        group.getUsers().remove(payer);
        groupRepository.save(group);
    }


}
