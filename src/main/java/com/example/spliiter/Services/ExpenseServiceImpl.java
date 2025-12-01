package com.example.spliiter.Services;

import com.example.spliiter.Exceptions.APIexception;
import com.example.spliiter.Exceptions.ResourceNotFound;
import com.example.spliiter.Model.ExpenseSplit;
import com.example.spliiter.Model.Expenses;
import com.example.spliiter.Model.Group;
import com.example.spliiter.Model.User;
import com.example.spliiter.Payloads.*;
import com.example.spliiter.Repositories.ExpenseSplitrepository;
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
import java.util.stream.Collectors;

@Service
public class ExpenseServiceImpl implements ExpenseService {
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private ExpensesRepository expensesRepository;
    @Autowired
    private GroupRepository groupRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ExpenseSplitrepository expenseSplitrepository;

    @Override
    @Transactional
    public void addExpenseToGroup(ExpensesDTO expensesDTO, Long groupId, Long userId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFound("Group ","Group Id",groupId));
        User payer = groupRepository.findUserByGroupIdAndUserId(groupId, userId)
                .orElseThrow(() -> new APIexception("User with ID " + userId + " is not a member of this group."));

        expensesDTO.setDate(new Date());
        Double amountOwed = expensesDTO.getAmount()/group.getUsers().size();

        Expenses expenses = new Expenses();
        expenses.setAmount(expensesDTO.getAmount());
        expenses.setDate(expensesDTO.getDate());
        expenses.setGroup(group);
        expenses.setPayer(payer);

        Expenses savedExpense = expensesRepository.save(expenses);

        List<User> userList= groupRepository.findUsersByGroupId(groupId);
        List<ExpenseSplit>  expenseSplitList = new ArrayList<>();
        for(User user:userList) {
            if (!user.getUserId().equals(userId)) {
                ExpenseSplit expenseSplit = new ExpenseSplit();
                expenseSplit.setUser(user);
                expenseSplit.setAmountOwned(amountOwed);
                expenseSplit.setExpenses(savedExpense);
                expenseSplitList.add(expenseSplit);
            }
        }
        expenseSplitrepository.saveAll(expenseSplitList);
    }

    @Override
    public ExpenseResponse getAllExpensesofGroup(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder, Long groupId) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFound("Group ","Group Id",groupId));

        Sort sorted = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNumber, pageSize,sorted);
        Page<Expenses> expensesPage = expensesRepository.findByGroup_GroupId(groupId,pageable);


        List<ExpensesDTO> expensesDTOS = expensesPage.getContent().stream()
                .map(expense -> {
                    ExpensesDTO dto = modelMapper.map(expense, ExpensesDTO.class);

                    List<ExpenseSplit> splits = expense.getExpensesSplit();

                    //Setting ExpenseListDTO manually as expenses have ExpenseList not its DTO
                    if (splits != null) {
                        List<ExpenseSplitDTO> splitDTOS = splits.stream()
                                .map(split -> {
                                    // MANUAL MAPPING START
                                    ExpenseSplitDTO splitDTO = new ExpenseSplitDTO();

                                    // 1. Map the User (ModelMapper is fine here)
                                    splitDTO.setUser(modelMapper.map(split.getUser(), UserDTO.class));

                                    // 2. Map the Amount explicitly (Fixes the name mismatch)
                                    // check if your entity getter is getAmountOwned() or getAmountOwed()
                                    splitDTO.setAmountOwned(Math.round(split.getAmountOwned() * 100.0)/100.0);

                                    return splitDTO;
                                    // MANUAL MAPPING END
                                })
                                .toList();
                        dto.setExpensesSplit(splitDTOS);
                    }

                    return dto;
                })
                .toList();

        ExpenseResponse expenseResponse = new ExpenseResponse();
        expenseResponse.setContent(expensesDTOS);
        expenseResponse.setPageNumber(expensesPage.getNumber());
        expenseResponse.setPageSize(expensesPage.getSize());
        expenseResponse.setTotalPages(expensesPage.getTotalPages());
        expenseResponse.setTotalElements(expensesPage.getTotalElements());
        expenseResponse.setLastPage(expensesPage.isLast());

        return expenseResponse;
    }

    @Transactional
    @Override
    public void updateExpenseSplit(Long expenseId, List<Long> userIdsInvolved) {
        // 1. Fetch Expense
        Expenses expense = expensesRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFound("Expense", "id", expenseId));

        // 2. Fetch the Group associated with this expense
        Group group = expense.getGroup();

        // 3. SECURITY CHECK: Validate that all requested users are actually in this group
        // We create a Set of valid IDs for O(1) lookup speed
        Set<Long> validGroupMemberIds = group.getUsers().stream()
                .map(User::getUserId)
                .collect(Collectors.toSet());

        for (Long incomingUserId : userIdsInvolved) {
            if (!validGroupMemberIds.contains(incomingUserId)) {
                throw new APIexception("Security Error: User ID " + incomingUserId +
                        " is not a member of Group " + group.getGroupId());
            }
        }
        // 2. DELETE old splits (Hard Reset)
        // Note: You need a method in repo: deleteByExpenses_ExpenseId
        expenseSplitrepository.deleteByExpenses(expense);

        // 3. Calculate New Share
        // Fetch the specific users involved (could be the whole group, or a subset)
        List<User> newUsersList = userRepository.findAllById(userIdsInvolved);

        Double newAmountOwed = expense.getAmount() / newUsersList.size();
        List<ExpenseSplit> newSplits = new ArrayList<>();

        // 4. Create New Splits
        for (User user : newUsersList) {
            // Skip the payer if you want, or include them with 0 debt,
            // logic depends on how you want to store it.
            if (!user.getUserId().equals(expense.getPayer().getUserId())) {
                ExpenseSplit split = new ExpenseSplit();
                split.setExpenses(expense);
                split.setUser(user);
                split.setAmountOwned(newAmountOwed);
                newSplits.add(split);
            }
        }

        // 5. Save New Splits
        expenseSplitrepository.saveAll(newSplits);
    }

    @Override
    public void deleteExpense(Long expenseId) {
        expensesRepository.deleteById(expenseId);
    }

}
