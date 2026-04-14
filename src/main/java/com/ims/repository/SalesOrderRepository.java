package com.ims.repository;

import com.ims.model.SalesOrder;
import com.ims.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for SalesOrder entity operations.
 */
@Repository
public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {

    /**
     * Find all sales orders by a specific user.
     */
    List<SalesOrder> findByUser(User user);

    /**
     * Find all sales orders within a date range.
     */
    List<SalesOrder> findBySaleDateBetween(LocalDateTime start, LocalDateTime end);

    /**
     * Calculate the total sales amount for a specific date.
     */
    @Query("SELECT SUM(s.totalAmount) FROM SalesOrder s WHERE DATE(s.saleDate) = :date")
    BigDecimal sumTotalByDate(@Param("date") LocalDate date);
}
