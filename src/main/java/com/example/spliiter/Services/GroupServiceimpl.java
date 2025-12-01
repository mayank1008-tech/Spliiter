package com.example.spliiter.Services;

import com.example.spliiter.Algorithm.GreedyDebtSimplification;
import com.example.spliiter.Exceptions.APIexception;
import com.example.spliiter.Exceptions.ResourceNotFound;
import com.example.spliiter.Model.ExpenseSplit;
import com.example.spliiter.Model.Expenses;
import com.example.spliiter.Model.Group;
import com.example.spliiter.Model.User;
import com.example.spliiter.Payloads.*;
import com.example.spliiter.Repositories.ExpensesRepository;
import com.example.spliiter.Repositories.GroupRepository;
import com.example.spliiter.Repositories.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class GroupServiceimpl implements GroupService {

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ExpensesRepository expensesRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GreedyDebtSimplification  greedyDebtSimplification;

    @Override
    public GroupResponse getAllGroups(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Sort sorted = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNumber, pageSize,sorted);
        Page<Group> groupPage = groupRepository.findAll(pageable);
        List<Group> groups = groupPage.getContent();

        // 3. Map to SUMMARY DTO (This fixes the mapping error)
        List<GroupSummaryDTO> groupDTOS = groups.stream()
                .map(group -> modelMapper.map(group, GroupSummaryDTO.class))
                .toList();

        // 4. Build Response
        GroupResponse groupResponse = new GroupResponse();
        groupResponse.setContent(groupDTOS); // This now accepts SummaryDTOs
        groupResponse.setPageNumber(groupPage.getNumber());
        groupResponse.setPageSize(groupPage.getSize());
        groupResponse.setTotalPages(groupPage.getTotalPages());
        groupResponse.setTotalElements(groupPage.getTotalElements());
        groupResponse.setLastPage(groupPage.isLast());

        return groupResponse;
    }

    @Override
    public void addGroup(GroupDTO groupDTO) {
        Group group = modelMapper.map(groupDTO, Group.class);
        Group temp = groupRepository.findByGroupname(group.getGroupname());
        if(temp != null) {
            throw new APIexception("Group already exists");
        }
        groupRepository.save(group);
    }

    @Override
    public void deleteGroup(Long id) {
        Optional<Group> fetchedgroup = groupRepository.findById(id);
        Group temp = fetchedgroup
                .orElseThrow(() -> new ResourceNotFound("Group","groupId",id));
        groupRepository.delete(temp);
    }

    // Inside GroupService
    @Override
    @Transactional
    public List<TransactionDTO> getGroupBalances(Long groupId) {
        List<Expenses> expenses = expensesRepository.findAllByGroup_GroupId(groupId);

        // Map: UserId -> Net Amount
        Map<Long, Double> balanceMap = new HashMap<>();

        for (Expenses expense : expenses) {
            User payer = expense.getPayer();

            // Loop through the splits (e.g., B owes 50)
            for (ExpenseSplit split : expense.getExpensesSplit()) {
                User borrower = split.getUser();
                Double amount = split.getAmountOwned();

                // 1. The Borrower OWES money (Negative)
                balanceMap.put(borrower.getUserId(),
                        balanceMap.getOrDefault(borrower.getUserId(), 0.0) - amount);

                // 2. The Payer IS OWED money (Positive)
                // We add the specific split amount to the payer here!
                balanceMap.put(payer.getUserId(),
                        balanceMap.getOrDefault(payer.getUserId(), 0.0) + amount);
            }
        }

        List<GreedyDebtSimplification.Settlement> settlements = greedyDebtSimplification.simplify(balanceMap);

        List<TransactionDTO> transactionDTOS = settlements.stream()
                .map(settlement -> {
                    String fromUser = userRepository.findById(settlement.getDebtorId()).get().getUsername();
                    String toUser = userRepository.findById(settlement.getCreditorId()).get().getUsername();

                    return new TransactionDTO(fromUser,toUser,Math.round(settlement.getAmount() * 100.0) / 100.0);
                })
                .toList();
        return transactionDTOS;
    }

    // Helper method to convert the Map<ID, Amount> to List<BalanceDTO>
//    private List<BalanceDTO> mapToBalanceDTOs(Map<Long, Double> balances) {
//        if (balances.isEmpty()) {
//            return new ArrayList<>();
//        }
//
//        // PERFORMANCE OPTIMIZATION:
//        // Instead of doing userRepository.findById() inside a loop (N+1 Problem),
//        // we extract all IDs and fetch all User objects in ONE single query.
//        Set<Long> userIds = balances.keySet();
//        List<User> users = userRepository.findAllById(userIds);
//
//        // Map the User entities to DTOs, adding the calculated balance
//        return users.stream()
//                .map(user -> {
//                    Double amount = balances.getOrDefault(user.getUserId(), 0.0);
//
//                    // Optional: Round to 2 decimal places to look clean
//                    double roundedAmount = Math.round(amount * 100.0) / 100.0;
//
//                    return new BalanceDTO(user.getUserId(), user.getUsername(), roundedAmount);
//                })
//                .toList();
//    }
}
