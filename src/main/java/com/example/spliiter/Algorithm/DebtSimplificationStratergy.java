package com.example.spliiter.Algorithm;

import com.example.spliiter.Payloads.TransactionDTO;

import java.util.List;
import java.util.Map;

public interface DebtSimplificationStratergy {
    List<GreedyDebtSimplification.Settlement> simplify(Map<Long, Double> netBalances);
}
