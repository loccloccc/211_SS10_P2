package re.dgnl.it211_session10_bai02.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderRequest {
    @NotNull(message = "userId không được để trống")
    private Long userId;

    @NotNull(message = "Giá trị đơn hàng không được để trống")
    @Min(value = 1, message = "Giá trị đơn hàng phải lớn hơn 0")
    private Double totalAmount;
}