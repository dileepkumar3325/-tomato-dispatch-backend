package com.tomato.dispatch.api;
import com.tomato.dispatch.domain.OrderEntity;import com.tomato.dispatch.service.OrderService;
import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api/support")
public class SupportController {
 private final OrderService orders;public SupportController(OrderService o){orders=o;}
 public record Ask(UUID order_id,String question){}
 @PostMapping("/ask") Map<String,Object> ask(@RequestBody Ask ask){
  if(ask.order_id()==null)throw new IllegalArgumentException("order_id is required");
  OrderEntity o=orders.get(ask.order_id());
  String q=ask.question()==null?"":ask.question().toLowerCase();
  String answer=switch(o.getStatus()){
   case PLACED -> "Your order has been placed and is awaiting restaurant/payment processing.";
   case ACCEPTED -> "Your order has been accepted and is being prepared or assigned.";
   case READY -> "Your food is ready and dispatch is finding an available rider.";
   case PICKED_UP -> "Your order has been picked up and is on the way.";
   case DELIVERED -> "Your order has been delivered.";
   case CANCELLED -> "Your order has been cancelled.";
  };
  if(q.contains("late")&&o.getReadyAt()!=null)answer+=" The order became ready at "+o.getReadyAt()+".";
  return Map.of("order_id",o.getId(),"status",o.getStatus(),"answer",answer,"source","order-service");
 }
}
