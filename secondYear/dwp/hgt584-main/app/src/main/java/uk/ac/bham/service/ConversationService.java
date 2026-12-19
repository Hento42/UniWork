package uk.ac.bham.service;

import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.bham.domain.Conversation;
import uk.ac.bham.repository.ConversationRepository;

import uk.ac.bham.repository.UserRepository;
import uk.ac.bham.security.AuthoritiesConstants;
import uk.ac.bham.security.SecurityUtils;

/**
 * Service Implementation for managing {@link uk.ac.bham.domain.Conversation}.
 */
@Service
@Transactional
public class ConversationService {

    private static final Logger LOG = LoggerFactory.getLogger(ConversationService.class);

    private final ConversationRepository conversationRepository;

    private final UserRepository userRepository;

    public ConversationService(ConversationRepository conversationRepository, UserRepository userRepository) {
        this.conversationRepository = conversationRepository;
        this.userRepository = userRepository;
    }

    /**
     * Save a conversation.
     *
     * @param conversation the entity to save.
     * @return the persisted entity.
     */
    public Conversation save(Conversation conversation) {
        LOG.debug("Request to save Conversation : {}", conversation);
        SecurityUtils.getCurrentUserLogin().flatMap(userRepository::findOneByLogin).ifPresent(conversation::setOwner);
        return conversationRepository.save(conversation);
    }

    /**
     * Update a conversation.
     *
     * @param conversation the entity to save.
     * @return the persisted entity.
     */
    public Conversation update(Conversation conversation) {
        LOG.debug("Request to update Conversation : {}", conversation);
        return conversationRepository.save(conversation);
    }

    /**
     * Partially update a conversation.
     *
     * @param conversation the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<Conversation> partialUpdate(Conversation conversation) {
        LOG.debug("Request to partially update Conversation : {}", conversation);

        return conversationRepository
            .findById(conversation.getId())
            .map(existingConversation -> {
                if (conversation.getTitle() != null) {
                    existingConversation.setTitle(conversation.getTitle());
                }
                if (conversation.getStartedAt() != null) {
                    existingConversation.setStartedAt(conversation.getStartedAt());
                }
                if (conversation.getArchived() != null) {
                    existingConversation.setArchived(conversation.getArchived());
                }
                if (conversation.getPinned() != null) {
                    existingConversation.setPinned(conversation.getPinned());
                }

                return existingConversation;
            })
            .map(conversationRepository::save);
    }

    /**
     * Get all the conversations.
     *
     * @param pageable the pagination information.
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public Page<Conversation> findAll(Pageable pageable) {
        LOG.debug("Request to get all Conversations");
        return conversationRepository.findAll(pageable);
    }

    /**
     * Get all the conversations with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<Conversation> findAllWithEagerRelationships(Pageable pageable) {
        return conversationRepository.findAllWithEagerRelationships(pageable);
    }

    /**
     * Get one conversation by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<Conversation> findOne(Long id) {
        LOG.debug("Request to get Conversation : {}", id);
        return conversationRepository
            .findOneWithEagerRelationships(id)
            .filter(
                conversation ->
                    SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.ADMIN) ||
                    conversation.getOwner().getLogin().equals(SecurityUtils.getCurrentUserLogin().orElse(null))
            );
    }

    /**
     * Delete the conversation by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Conversation : {}", id);
        conversationRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<Conversation> findAllForCurrentUser(Pageable pageable) {
        if (SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.ADMIN)) {
            return conversationRepository.findAllWithEagerRelationships(pageable);
        }
        String login = SecurityUtils.getCurrentUserLogin().orElseThrow();
        return conversationRepository.findByOwnerLogin(login, pageable);
    }
}
