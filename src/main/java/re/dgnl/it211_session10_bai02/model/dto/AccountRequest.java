package re.dgnl.it211_session10_bai02.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AccountRequest {
    @NotNull(message = "userId không được để trống")
    private Long userId;

    @NotNull(message = "Số dư ban đầu không được để trống")
    @Min(value = 0, message = "Số dư không được nhỏ hơn 0")
    private Double balance;
}