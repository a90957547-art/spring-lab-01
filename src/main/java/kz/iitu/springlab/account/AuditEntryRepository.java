package kz.iitu.springlab.account;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditEntryRepository extends JpaRepository<AuditEntry, Long> {

    long countByAction(String action);
}
