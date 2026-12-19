package uk.ac.bham.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uk.ac.bham.domain.Conversation;

/**
 * Spring Data JPA repository for the Conversation entity.
 */
@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    @Query("select conversation from Conversation conversation where conversation.owner.login = ?#{authentication.name}")
    List<Conversation> findByOwnerIsCurrentUser();

    default Optional<Conversation> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Conversation> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Conversation> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select conversation from Conversation conversation left join fetch conversation.model left join fetch conversation.owner",
        countQuery = "select count(conversation) from Conversation conversation"
    )
    Page<Conversation> findAllWithToOneRelationships(Pageable pageable);

    @Query("select conversation from Conversation conversation left join fetch conversation.model left join fetch conversation.owner")
    List<Conversation> findAllWithToOneRelationships();

    @Query(
        "select conversation from Conversation conversation left join fetch conversation.model left join fetch conversation.owner where conversation.id =:id"
    )
    Optional<Conversation> findOneWithToOneRelationships(@Param("id") Long id);

    Page<Conversation> findByOwnerLogin(String login, Pageable pageable);
}
