package com.tomato.dispatch.repo;
import com.tomato.dispatch.domain.Offer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface OfferRepository extends JpaRepository<Offer,UUID> {
 List<Offer> findByRiderIdAndState(UUID riderId,String state);
 Optional<Offer> findByIdAndRiderId(UUID id,UUID riderId);
 List<Offer> findByStateAndExpiresAtBefore(String state,java.time.Instant now);
 boolean existsByOrderIdAndState(UUID orderId,String state);
}
