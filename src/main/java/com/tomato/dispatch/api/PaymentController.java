package com.tomato.dispatch.api;
import com.tomato.dispatch.service.PaymentService;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/payments")
public class PaymentController {
 private final PaymentService service;public PaymentController(PaymentService s){service=s;}
 @PostMapping("/webhook") ResponseEntity<Void> webhook(@RequestHeader("X-Signature")String sig,@RequestBody byte[] raw){service.webhook(sig,raw);return ResponseEntity.ok().build();}
}
