
package com.creditbook.repository;

import com.creditbook.entity.Transaction;
import com.creditbook.entity.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByCustomerIdOrderByTxnDateDescIdDesc(Long customerId);

    boolean existsByCustomerId(Long customerId);

    boolean existsByCustomerIdAndTypeAndDueDateBefore(
            Long customerId, TransactionType type, LocalDate date);

    List<Transaction> findByTypeAndFineAppliedFalseAndDueDateBefore(
            TransactionType type, LocalDate date);

    // Sum queries
    @Query("select sum(t.amount) from Transaction t where t.customer.id = :customerId and t.type in :types")
    BigDecimal sumByCustomerAndTypes(
            @Param("customerId") Long customerId,
            @Param("types") Collection<TransactionType> types);

    @Query("select sum(t.amount) from Transaction t where t.type in :types")
    BigDecimal sumByTypes(@Param("types") Collection<TransactionType> types);

    @Query("select sum(t.amount) from Transaction t where t.type = :type and t.txnDate between :from and :to")
    BigDecimal sumByTypeBetween(
            @Param("type") TransactionType type,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    // Dashboard chart
    List<Transaction> findByTxnDateBetween(LocalDate from, LocalDate to);

    // Dashboard recent activity
    List<Transaction> findTop10ByOrderByIdDesc();

    // Fines added today
    long countByTypeAndTxnDate(TransactionType type, LocalDate date);

    // Monthly report: all branches
    @Query("select t from Transaction t join fetch t.customer where t.txnDate between :from and :to")
    List<Transaction> findForReport(
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    // Monthly report: one branch
    @Query("select t from Transaction t join fetch t.customer "
            + "where t.txnDate between :from and :to and t.branch.id = :branchId")
    List<Transaction> findForReportByBranch(
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            @Param("branchId") Long branchId);
}
