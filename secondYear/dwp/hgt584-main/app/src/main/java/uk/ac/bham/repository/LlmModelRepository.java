package uk.ac.bham.repository;

import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;
import uk.ac.bham.domain.LlmModel;

import java.util.List;

/**
 * Spring Data JPA repository for the LlmModel entity.
 */
@SuppressWarnings("unused")
@Repository
public interface LlmModelRepository extends JpaRepository<LlmModel, Long> {
    List<LlmModel> findByActiveTrueOrderByNameAsc();
}
