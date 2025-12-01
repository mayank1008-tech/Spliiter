package com.example.spliiter.Payloads;

import lombok.Data;

@Data
public class GroupSummaryDTO {
    private Long id;       // Or groupId, depending on your Entity naming
    private String groupname;
}