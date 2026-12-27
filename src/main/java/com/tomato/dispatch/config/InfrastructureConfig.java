package com.tomato.dispatch.config;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class InfrastructureConfig {
 public static final String DISPATCH_QUEUE = "dispatch.ready";
 @Bean Queue dispatchQueue() { return QueueBuilder.durable(DISPATCH_QUEUE).build(); }
 @Bean DirectExchange dispatchExchange() { return new DirectExchange("tomato.events"); }
 @Bean Binding dispatchBinding(Queue dispatchQueue, DirectExchange dispatchExchange) {
  return BindingBuilder.bind(dispatchQueue).to(dispatchExchange).with("order.ready");
 }
}
