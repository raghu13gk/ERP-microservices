package com.example.order.service;

import com.example.order.dto.OrderItemRequest;
import com.example.order.dto.OrderRequest;
import com.example.order.model.Order;
import com.example.order.model.OrderItem;
import com.example.order.repository.OrderRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
  private final OrderRepository repo;
  private final RestTemplate rest = new RestTemplate();

  public OrderService(OrderRepository repo) { this.repo = repo; }

  public Order createOrder(OrderRequest req, String authToken) {
    List<OrderItem> items = new ArrayList<>();
    BigDecimal total = BigDecimal.ZERO;

    for (OrderItemRequest it : req.getItems()) {
      // call product-service to fetch price
      String url = String.format("http://product:8082/api/products/%d", it.getProductId());
      org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
      headers.set("X-AUTH-TOKEN", authToken);
      org.springframework.http.HttpEntity<Void> entity = new org.springframework.http.HttpEntity<>(headers);

      ResponseEntity<java.util.Map> resp = rest.exchange(url, org.springframework.http.HttpMethod.GET, entity, java.util.Map.class);
      if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
        throw new RuntimeException("Failed to fetch product " + it.getProductId());
      }
      Object priceObj = resp.getBody().get("price");
      BigDecimal price = new BigDecimal(priceObj.toString());

      OrderItem oi = new OrderItem();
      oi.setProductId(it.getProductId());
      oi.setQty(it.getQty());
      oi.setPrice(price);
      items.add(oi);

      total = total.add(price.multiply(new BigDecimal(it.getQty())));
    }

    Order o = new Order();
    o.setCustomerName(req.getCustomerName());
    o.setItems(items);
    o.setTotal(total);
    return repo.save(o);
  }
}
