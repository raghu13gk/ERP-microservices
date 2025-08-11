package com.example.product.controller;

import com.example.product.model.Product;
import com.example.product.repository.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
  private final ProductRepository repo;
  public ProductController(ProductRepository repo) { this.repo = repo; }

  @PostMapping
  public ResponseEntity<Product> create(@RequestHeader(value = "X-AUTH-TOKEN", required = false) String token,
                                        @RequestBody Product p) {
    // demo auth: token required
    if (token == null || !"demo-token-123".equals(token)) return ResponseEntity.status(401).build();
    return ResponseEntity.ok(repo.save(p));
  }

  @GetMapping
  public List<Product> list() { return repo.findAll(); }

  @GetMapping("/{id}")
  public ResponseEntity<Product> get(@PathVariable Long id) {
    return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
  }

  @PutMapping("/{id}")
  public ResponseEntity<Product> update(@RequestHeader(value = "X-AUTH-TOKEN", required = false) String token,
                                        @PathVariable Long id, @RequestBody Product body) {
    if (token == null || !"demo-token-123".equals(token)) return ResponseEntity.status(401).build();
    return repo.findById(id).map(p -> {
      p.setName(body.getName()); p.setSku(body.getSku()); p.setPrice(body.getPrice()); p.setStock(body.getStock());
      repo.save(p); return ResponseEntity.ok(p);
    }).orElse(ResponseEntity.notFound().build());
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@RequestHeader(value = "X-AUTH-TOKEN", required = false) String token,
                                     @PathVariable Long id) {
    if (token == null || !"demo-token-123".equals(token)) return ResponseEntity.status(401).build();
    repo.deleteById(id);
    return ResponseEntity.noContent().build();
  }
}
