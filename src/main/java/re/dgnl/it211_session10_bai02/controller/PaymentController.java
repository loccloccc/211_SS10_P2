package re.dgnl.it211_session10_bai02.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import re.dgnl.it211_session10_bai02.model.dto.AccountRequest;
import re.dgnl.it211_session10_bai02.model.dto.OrderRequest;
import re.dgnl.it211_session10_bai02.model.dto.PaymentRequest;
import re.dgnl.it211_session10_bai02.model.entity.Order;
import re.dgnl.it211_session10_bai02.model.entity.User;
import re.dgnl.it211_session10_bai02.model.entity.UserAccount;
import re.dgnl.it211_session10_bai02.service.PaymentService;

@RestController
@RequestMapping("/api")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // POST: http://localhost:8080/api/users
    @PostMapping("/users")
    public ResponseEntity<User> createUser(@RequestBody User user) {
        return ResponseEntity.ok(paymentService.createUser(user));
    }

    // POST: http://localhost:8080/api/accounts
    @PostMapping("/accounts")
    public ResponseEntity<UserAccount> createAccount(@Valid @RequestBody AccountRequest request) {
        return ResponseEntity.ok(paymentService.createAccount(request.getUserId(), request.getBalance()));
    }

    // POST: http://localhost:8080/api/orders
    @PostMapping("/orders")
    public ResponseEntity<Order> createOrder(@Valid @RequestBody OrderRequest request) {
        return ResponseEntity.ok(paymentService.createOrder(request.getUserId(), request.getTotalAmount()));
    }

    // POST: http://localhost:8080/api/payment/pay
    @PostMapping("/payment/pay")
    public ResponseEntity<String> payOrder(@Valid @RequestBody PaymentRequest request) {
        paymentService.processPayment(request.getOrderId(), request.getUserId(), request.getAmount());
        return ResponseEntity.ok("Giao dịch thanh toán được thực thi thành công!");
    }
}