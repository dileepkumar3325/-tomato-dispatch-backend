package com.tomato.dispatch.repo;
import com.tomato.dispatch.domain.Rider;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface RiderRepository extends JpaRepository<Rider,UUID> {
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select r from Rider r where r.id=:id")
 Optional<Rider> findLocked(@Param("id") UUID id);
}
