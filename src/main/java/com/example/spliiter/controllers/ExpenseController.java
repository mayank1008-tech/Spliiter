package com.example.spliiter.controllers;

import com.example.spliiter.Config.AppConst;
import com.example.spliiter.Model.Expenses;
import com.example.spliiter.Payloads.ExpenseResponse;
import com.example.spliiter.Payloads.ExpensesDTO;
import com.example.spliiter.Payloads.SplitUpdateRequestDTO;
import com.example.spliiter.Repositories.ExpensesRepository;
import com.example.spliiter.Services.ExpenseService;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class ExpenseController {
    @Autowired
    private ExpenseService expenseService;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private ExpensesRepository expensesRepository;

    @PostMapping("/expense/group/{groupId}/user/{userId}")
    public ResponseEntity<String> addExpense(@Valid @RequestBody ExpensesDTO expensesDTO, @PathVariable Long groupId, @PathVariable Long userId) {
        expenseService.addExpenseToGroup(expensesDTO, groupId, userId);
        return ResponseEntity.ok().body("Expenses added successfully");
    }

    @GetMapping("/expense/{groupId}")
    public ResponseEntity<ExpenseResponse> getExpense(@RequestParam(name = "pageNumber", defaultValue = AppConst.PAGE_NUMBER, required = false) Integer pageNumber,
                                                      @RequestParam(name = "pageSize", defaultValue = AppConst.PAGE_SIZE, required = false) Integer pageSize,
                                                      @RequestParam(name = "sortBy", defaultValue = "expenseId", required = false) String sortBy,
                                                      @RequestParam(name = "sortOrder", defaultValue = AppConst.SORT_ORDER, required = false) String sortOrder,
                                                      @PathVariable Long groupId) {
        ExpenseResponse expenseResponse = expenseService.getAllExpensesofGroup(pageNumber, pageSize, sortBy, sortOrder, groupId);
        return ResponseEntity.ok().body(expenseResponse);
    }

    @PutMapping("/expense/{expenseId}")
    public ResponseEntity<String> updateExpense(@PathVariable Long expenseId, @Valid @RequestBody SplitUpdateRequestDTO splitUpdateRequestDTO) {
        expenseService.updateExpenseSplit(expenseId, splitUpdateRequestDTO.getUsersInvolved());
        return ResponseEntity.ok().body("Expenses updated successfully");
    }
    @DeleteMapping("/expense/{expenseId}")
    public ResponseEntity<String> deleteExpense(@PathVariable Long expenseId) {
        expenseService.deleteExpense(expenseId);
        return ResponseEntity.ok().body("Expenses deleted successfully");
    }
}
