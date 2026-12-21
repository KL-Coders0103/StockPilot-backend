package com.stockpilot.expense.repository;

import com.stockpilot.expense.entity.Expense;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExpenseRepository
        extends JpaRepository<Expense, UUID> {

    List<Expense>
        findByBusinessIdAndBranchIdAndStatusOrderByExpenseDateDesc(

                UUID businessId,

                UUID branchId,

                String status
        );

    Optional<Expense>
        findByIdAndBusinessIdAndBranchIdAndStatus(

                UUID id,

                UUID businessId,

                UUID branchId,

                String status
        );
}