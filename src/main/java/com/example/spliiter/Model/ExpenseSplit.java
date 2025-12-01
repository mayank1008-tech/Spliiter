package com.example.spliiter.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExpenseSplit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long expenseSplitId;

    @ManyToOne
    @JoinColumn(name = "ower_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "expense_id")
    private Expenses expenses;

    private Double amountOwned;

}
