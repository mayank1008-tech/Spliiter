package com.example.spliiter.Services;

import com.example.spliiter.Payloads.ExpenseResponse;
import com.example.spliiter.Payloads.ExpensesDTO;
import jakarta.validation.Valid;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

public interface ExpenseService {
    void addExpenseToGroup(@Valid ExpensesDTO expensesDTO, Long groupId, Long userId);

    void updateExpenseSplit(Long expenseId, List<Long> userIdsInvolved);

    ExpenseResponse getAllExpensesofGroup(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder, Long groupId);

    void deleteExpense(Long expenseId);
}
