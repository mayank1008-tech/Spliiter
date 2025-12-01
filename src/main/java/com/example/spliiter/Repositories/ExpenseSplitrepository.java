package com.example.spliiter.Repositories;

import com.example.spliiter.Model.ExpenseSplit;
import com.example.spliiter.Model.Expenses;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.RequestBody;

@Repository
public interface ExpenseSplitrepository extends JpaRepository<ExpenseSplit, Long> {
    void deleteByExpenses(Expenses expense);
}
