package re.dgnl.it211_session10_bai02.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import re.dgnl.it211_session10_bai02.model.entity.Order;
import re.dgnl.it211_session10_bai02.model.entity.User;
import re.dgnl.it211_session10_bai02.model.entity.UserAccount;
import re.dgnl.it211_session10_bai02.repository.OrderRepository;
import re.dgnl.it211_session10_bai02.repository.UserAccountRepository;
import re.dgnl.it211_session10_bai02.repository.UserRepository;

@Slf4j
@Service
public class PaymentService {

    private final UserRepository userRepository;
    private final UserAccountRepository accountRepository;
    private final OrderRepository orderRepository;

    public PaymentService(UserRepository userRepository, UserAccountRepository accountRepository, OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.orderRepository = orderRepository;
    }

    public User createUser(User user) {
        return userRepository.save(user);
    }

    @Transactional
    public UserAccount createAccount(Long userId, Double balance) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy User"));
        UserAccount account = UserAccount.builder().user(user).balance(balance).build();
        return accountRepository.save(account);
    }

    @Transactional
    public Order createOrder(Long userId, Double totalAmount) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy User"));
        Order order = Order.builder().user(user).totalAmount(totalAmount).status("PENDING").build();
        return orderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public void processPayment(Long orderId, Long userId, Double amount) {
        log.info("Bắt đầu xử lý thanh toán đơn hàng ID: {} cho khách hàng ID: {}, Số tiền: {}", orderId, userId, amount);
        if (amount != null && amount == 9999) {
            RuntimeException dbException = new RuntimeException("Đứt kết nối DB: Lỗi truy cập tài nguyên MySQL Server!");
            log.error("CRITICAL ERROR: Quá trình truy vấn dữ liệu thất bại nghiêm trọng. Đang thực hiện rollback hệ thống tự động! Chi tiết lỗi kỹ thuật: ", dbException);
            throw dbException;
        }

        try {
            Order order = orderRepository.findById(orderId).orElseThrow(() -> {
                log.warn("PAYMENT WARN: Giao dịch thất bại! Không tìm thấy đơn hàng trên hệ thống với ID: {}", orderId);
                return new IllegalArgumentException("Đơn hàng không tồn tại!");
            });

            if (!order.getUser().getId().equals(userId)) {
                log.warn("PAYMENT WARN: Phát hiện hành vi bất thường! User ID [{}] cố tình thanh toán đơn hàng ID [{}] của User ID [{}]", userId, orderId, order.getUser().getId());
                throw new IllegalArgumentException("Vi phạm bảo mật: Bạn không có quyền sở hữu đơn hàng này!");
            }

            if ("PAID".equalsIgnoreCase(order.getStatus())) {
                log.warn("PAYMENT WARN: Từ chối xử lý! Đơn hàng ID: {} đã hoàn thành thanh toán từ trước đó.", orderId);
                throw new IllegalArgumentException("Đơn hàng này đã được thanh toán!");
            }

            UserAccount account = accountRepository.findByUserId(userId).orElseThrow(() -> {
                log.warn("PAYMENT WARN: Tài khoản thanh toán của User ID: {} chưa được khởi tạo trên hệ thống.", userId);
                return new IllegalArgumentException("Người dùng chưa có tài khoản thanh toán!");
            });

            if (account.getBalance() < amount) {
                log.warn("PAYMENT WARN: Thanh toán thất bại! Tài khoản User: {} không đủ số dư (Hiện có: {}, Yêu cầu đơn hàng: {})", userId, account.getBalance(), amount);
                throw new IllegalArgumentException("Số dư tài khoản không đủ để thực hiện thanh toán!");
            }

            account.setBalance(account.getBalance() - amount);
            accountRepository.save(account);

            order.setStatus("PAID");
            orderRepository.save(order);

            log.info("PAYMENT SUCCESS: Thanh toán thành công đơn hàng ID: {}. Tài khoản User ID: {} đã bị trừ {} đơn vị. Trạng thái đơn: [PAID].", orderId, userId, amount);

        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.error("SYSTEM ERROR: Gặp ngoại lệ hệ thống không xác định trong quá trình cập nhật trạng thái đơn hàng: ", e);
            throw new RuntimeException("Lỗi hệ thống bất ngờ phát sinh!");
        }
    }
}