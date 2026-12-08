package com.readva.api.account.infrastructure;

import com.readva.api.account.domain.ReaderAccount;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReaderAccountRepository extends JpaRepository<ReaderAccount, UUID> {
    boolean existsByNormalizedEmail(String normalizedEmail);

    Optional<ReaderAccount> findByNormalizedEmail(String normalizedEmail);

    boolean existsByUsernameIgnoreCaseAndIdNot(String username, UUID id);

    List<ReaderAccount> findTop20ByUsernameStartingWithIgnoreCaseAndIdNotOrderByUsernameAsc(
            String username, UUID id);
}
