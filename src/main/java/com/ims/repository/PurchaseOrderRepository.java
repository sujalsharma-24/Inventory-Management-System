package com.ims.repository;

import com.ims.model.PurchaseOrder;
import com.ims.model.Supplier;
import com.ims.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for PurchaseOrder entity operations.
 */
@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

    /**
     * Find all purchase orders for a specific supplier.
     */
    List<PurchaseOrder> findBySupplier(Supplier supplier);

    /**
     * Find all purchase orders within a date range.
     */
    List<PurchaseOrder> findByPurchaseDateBetween(LocalDateTime start, LocalDateTime end);

    /**
     * Find all purchase orders made by a specific user.
     */
    List<PurchaseOrder> findByUser(User user);
}
