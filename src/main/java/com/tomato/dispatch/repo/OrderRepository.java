package com.tomato.dispatch.repo;
import com.tomato.dispatch.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface OrderRepository extends JpaRepository<OrderEntity,UUID> {
 Optional<OrderEntity> findByIdempotencyKey(String key);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select o from OrderEntity o where o.id=:id")
 Optional<OrderEntity> findLocked(@Param("id") UUID id);
}
