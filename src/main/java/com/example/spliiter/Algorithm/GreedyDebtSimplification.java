package com.example.spliiter.Algorithm;

import com.example.spliiter.Payloads.TransactionDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

@Component
public class GreedyDebtSimplification implements DebtSimplificationStratergy {
    @Data
    @AllArgsConstructor
    public static class Settlement {
        private Long debtorId;
        private Long creditorId;
        private Double amount;
    }

    @Override
    public List<Settlement> simplify(Map<Long, Double> netBalances) {
        List<Settlement> list = new ArrayList<>();

        //Defining Heaps
        PriorityQueue<Long> creditors = new PriorityQueue<>((id1, id2) ->
                Double.compare(netBalances.get(id2), netBalances.get(id1)));

        PriorityQueue<Long> debtors = new PriorityQueue<>((id1, id2)->
                Double.compare(netBalances.get(id1), netBalances.get(id2)));

        //Separating those heaps
        for(Map.Entry<Long, Double> entry : netBalances.entrySet()){
            if(entry.getValue() > 0.01){
                creditors.add(entry.getKey());
            }
            if(entry.getValue() < -0.01){
                debtors.add(entry.getKey());
            }
        }

        while(!creditors.isEmpty() && !debtors.isEmpty()){

            //Fetching the first index
            Long debtorId = debtors.poll();
            Long creditorId = creditors.poll();

            //Calculating Settlement(always positive)
            double debAmount = Math.abs(netBalances.get(debtorId)); //Neg ko pos kara
            double credAmount = Math.abs(netBalances.get(creditorId));//Already pos tha
            double settle = Math.min(debAmount, credAmount); //Min vala dhunda jo ki settle hoga

            list.add(new Settlement(debtorId, creditorId, settle));

            //Either of them will be 0 or both 0
            double remainingDebt = debAmount - settle;
            double remainingCredit = credAmount - settle;

            //Updating money in map so that heap can again sort it
            netBalances.put(debtorId, -remainingDebt); //Neg isliye kara as it was calc from debAmount which was positive
            netBalances.put(creditorId, remainingCredit);

            if(remainingDebt > 0.01){
                debtors.add(debtorId);
            }
            if(remainingCredit > 0.01){
                creditors.add(creditorId);
            }
        }
        return list;
    }
}
