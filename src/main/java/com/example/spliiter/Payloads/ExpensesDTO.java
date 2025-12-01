package com.example.spliiter.Payloads;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExpensesDTO {

    private Long id;

    @NotNull
    private Double amount;

    private UserDTO payer;

    private GroupSummaryDTO group;

    private List<ExpenseSplitDTO> expensesSplit;

    private Date date;
}
