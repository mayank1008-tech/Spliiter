package com.example.spliiter.Repositories;

import com.example.spliiter.Model.Expenses;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpensesRepository extends JpaRepository<Expenses, Long> {
    Page<Expenses> findByGroup_GroupId(Long groupId, Pageable pageable);

    List<Expenses> findAllByGroup_GroupId(Long groupId);
}
