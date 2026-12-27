package com.tomato.dispatch.repo;
import com.tomato.dispatch.domain.PaymentEvent;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PaymentEventRepository extends JpaRepository<PaymentEvent,String> {}
