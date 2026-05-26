package re.dgnl.it211_session10_bai02.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import re.dgnl.it211_session10_bai02.model.entity.UserAccount;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByUserId(Long userId);
}
