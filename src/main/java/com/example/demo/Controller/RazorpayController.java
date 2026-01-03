package com.example.demo.Controller;

import java.util.HashMap;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.Model.OrderEntity;
import com.example.demo.Repository.OrderRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;

@RestController
@RequestMapping("/payment")
public class RazorpayController {

    @Autowired
    private OrderRepository orderRepo;

    @Autowired
    private RazorpayClient razorpayClient;

    @Value("${razorpay.key.id}")
    private String razorpayKey;

    @PostMapping("/create-order")
    public ResponseEntity<Map<String, Object>> createOrder(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String course,
            @RequestParam int amount) throws Exception {

        // 1️⃣ Create Razorpay Order
        JSONObject options = new JSONObject();
        options.put("amount", amount * 100); // paise
        options.put("currency", "INR");
        options.put("receipt", "rcpt_" + System.currentTimeMillis());

        Order razorpayOrder = razorpayClient.orders.create(options);

        // 2️⃣ Save order in DB
        OrderEntity order = new OrderEntity();
        order.setName(name);
        order.setEmail(email);
        order.setPhone(phone);
        order.setCourse(course);
        order.setAmount(amount);
        order.setOrderStatus("CREATED");
        order.setRazorpayOrderId(razorpayOrder.get("id"));

        orderRepo.save(order);

        // 3️⃣ Send required data to frontend
        Map<String, Object> response = new HashMap<>();
        response.put("key", razorpayKey);
        response.put("orderId", razorpayOrder.get("id"));
        response.put("amount", razorpayOrder.get("amount"));

        return ResponseEntity.ok(response);
    }
}
