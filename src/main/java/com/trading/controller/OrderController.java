package com.trading.controller;

import com.trading.dto.request.CreateOrderRequest;
import com.trading.model.Coin;
import com.trading.model.Order;
import com.trading.model.User;
import com.trading.model.WalletTransaction;
import com.trading.service.CoinService;
import com.trading.service.OrderService;
import com.trading.service.UserService;
import com.trading.utils.OrderType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    private final UserService userService;

    private final CoinService coinService;

    public OrderController(OrderService orderService, UserService userService, CoinService coinService) {
        this.orderService = orderService;
        this.userService = userService;
        this.coinService = coinService;
    }

    @PostMapping("/pay")
    public ResponseEntity<Order> payOrderPayment(
            @RequestHeader("Authorization") String jwt,
            @RequestBody CreateOrderRequest req
    ) throws Exception {
        User user = userService.findByUserProfileByJwtToken(jwt);
        Coin coin = coinService.findById(req.getCoinId());

        Order order = orderService.processOrder(coin, req.getQuantity(), req.getOrderType(), user);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrderById(
            @RequestHeader("Authorization") String jwt,
            @PathVariable Long orderId
    ) throws Exception {
        User user = userService.findByUserProfileByJwtToken(jwt);

        Order order = orderService .getOrderById(orderId);

        if(order.getUser().getId() == user.getId()) {
            return ResponseEntity.ok(order);
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders(
            @RequestHeader("Authorization") String jwt,
            @RequestParam(required = false) OrderType order_type,
            @RequestParam(required = false) String asset_symbol
    ) throws Exception {
        User user = userService.findByUserProfileByJwtToken(jwt);

        List<Order> orders = orderService.getAllOrdersOfUser(user.getId(), order_type,asset_symbol);
        return ResponseEntity.ok(orders);
    }

}
