
package bo.edu.ucb.accounting.repository;

import bo.edu.ucb.accounting.entity.Journal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JournalRepository extends JpaRepository<Journal, Long> {
    List<Journal> findBySourceDocument(String sourceDocument);
    void deleteBySourceDocument(String sourceDocument);
}
