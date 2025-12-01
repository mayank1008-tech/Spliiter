package com.example.spliiter.Payloads;

import com.example.spliiter.Model.Expenses;
import com.example.spliiter.Model.User;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GroupDTO {

    private Long id;

    @NotBlank
    @Size(min = 3, max = 50)
    private String groupname;

    private List<UserDTO> users;


}
