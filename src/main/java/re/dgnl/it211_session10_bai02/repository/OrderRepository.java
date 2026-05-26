package re.dgnl.it211_session10_bai02.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import re.dgnl.it211_session10_bai02.model.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {}
