package com.example.spliiter.Payloads;

import lombok.Data;

import java.util.List;

@Data
public class SplitUpdateRequestDTO {

    private List<Long> usersInvolved;
}
