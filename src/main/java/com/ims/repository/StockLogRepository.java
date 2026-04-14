package com.ims.repository;

import com.ims.model.StockLog;
import com.ims.enums.ChangeType;
import com.ims.model.Product;
import com.ims.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for StockLog entity operations.
 */
@Repository
public interface StockLogRepository extends JpaRepository<StockLog, Long> {

    /**
     * Find all stock logs for a specific product.
     */
    List<StockLog> findByProduct(Product product);

    /**
     * Find all stock logs made by a specific user.
     */
    List<StockLog> findByUser(User user);

    /**
     * Find all stock logs of a specific change type.
     */
    List<StockLog> findByChangeType(ChangeType type);

    /**
     * Find all stock logs after a specific date/time.
     */
    List<StockLog> findByChangedAtAfter(LocalDateTime date);
}
