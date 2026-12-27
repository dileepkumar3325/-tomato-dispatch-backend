package com.tomato.dispatch.api;
import com.tomato.dispatch.domain.*;import com.tomato.dispatch.service.OrderService;
import jakarta.validation.constraints.*;import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;import java.util.*;
@RestController @RequestMapping("/api/orders")
public class OrderController {
 private final OrderService service;public OrderController(OrderService s){service=s;}
 public record CreateOrder(@NotNull UUID customer_id,@NotNull UUID restaurant_id,@DecimalMin("0.01") BigDecimal total,@DecimalMin("-90") @DecimalMax("90") double lat,@DecimalMin("-180") @DecimalMax("180") double lng){}
 public record StatusRequest(@NotNull OrderStatus status){}
 private Map<String,Object> dto(OrderEntity o){return Map.of("id",o.getId(),"status",o.getStatus(),"total",o.getTotal(),"rider_id",o.getRiderId()==null?"":o.getRiderId());}
 @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
 @PostMapping public Map<String,Object> create(@RequestHeader("Idempotency-Key") String key,@RequestBody CreateOrder r){
  return dto(service.create(r.customer_id(),r.restaurant_id(),r.total(),r.lat(),r.lng(),key));
 }
 @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('RESTAURANT','ADMIN')")
 @PostMapping("/{id}/status") public Map<String,Object> status(@PathVariable UUID id,@RequestBody StatusRequest r){return dto(service.status(id,r.status()));}
 @GetMapping("/{id}") public Map<String,Object> get(@PathVariable UUID id){return dto(service.get(id));}
}
