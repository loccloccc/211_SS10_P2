package re.dgnl.it211_session10_bai02.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaymentRequest {
    @NotNull(message = "orderId không được để trống")
    private Long orderId;

    @NotNull(message = "userId không được để trống")
    private Long userId;

    @NotNull(message = "Số tiền thanh toán không được để trống")
    @Min(value = 1, message = "Số tiền thanh toán phải lớn hơn 0")
    private Double amount;
}