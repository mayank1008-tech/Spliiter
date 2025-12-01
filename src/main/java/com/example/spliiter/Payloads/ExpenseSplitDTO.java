package com.example.spliiter.Payloads;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExpenseSplitDTO {
    private UserDTO user; // Re-use your summary DTO (id, name, email)
    private Double amountOwned;
}
