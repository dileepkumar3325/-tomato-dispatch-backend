package com.tomato.dispatch.domain;
import jakarta.persistence.*;
@Entity @Table(name="payment_events")
public class PaymentEvent {
 @Id private String id;
 @Column(nullable=false) private String eventType;
 protected PaymentEvent(){}
 public PaymentEvent(String id,String type){this.id=id;this.eventType=type;}
}
