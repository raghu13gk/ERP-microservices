package com.example.order.controller;

import com.example.order.dto.OrderRequest;
import com.example.order.model.Order;
import com.example.order.repository.OrderRepository;
import com.example.order.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
  private final OrderService svc;
  private final OrderRepository repo;

  public OrderController(OrderService svc, OrderRepository repo) {
    this.svc = svc; this.repo = repo;
  }

  @PostMapping
  public ResponseEntity<Order> create(@RequestHeader(value = "X-AUTH-TOKEN", required = false) String token,
                                      @RequestBody OrderRequest req) {
    if (token == null || !"demo-token-123".equals(token)) return ResponseEntity.status(401).build();
    try {
      Order o = svc.createOrder(req, token);
      return ResponseEntity.ok(o);
    } catch (Exception e) {
      return ResponseEntity.badRequest().build();
    }
  }

  @GetMapping
  public List<Order> list() { return repo.findAll(); }

  @GetMapping("/{id}")
  public ResponseEntity<Order> get(@PathVariable Long id) {
    return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }
}
