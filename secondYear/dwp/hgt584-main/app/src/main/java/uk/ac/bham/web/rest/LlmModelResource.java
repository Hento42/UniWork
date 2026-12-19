package uk.ac.bham.web.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;
import uk.ac.bham.domain.LlmModel;
import uk.ac.bham.repository.LlmModelRepository;
import uk.ac.bham.web.rest.errors.BadRequestAlertException;

/**
 * REST controller for managing {@link uk.ac.bham.domain.LlmModel}.
 */
@RestController
@RequestMapping("/api/llm-models")
@Transactional
public class LlmModelResource {

    private static final Logger LOG = LoggerFactory.getLogger(LlmModelResource.class);

    private static final String ENTITY_NAME = "llmModel";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final LlmModelRepository llmModelRepository;

    public LlmModelResource(LlmModelRepository llmModelRepository) {
        this.llmModelRepository = llmModelRepository;
    }

    /**
     * {@code POST  /llm-models} : Create a new llmModel.
     *
     * @param llmModel the llmModel to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new llmModel, or with status {@code 400 (Bad Request)} if the llmModel has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<LlmModel> createLlmModel(@Valid @RequestBody LlmModel llmModel) throws URISyntaxException {
        LOG.debug("REST request to save LlmModel : {}", llmModel);
        if (llmModel.getId() != null) {
            throw new BadRequestAlertException("A new llmModel cannot already have an ID", ENTITY_NAME, "idexists");
        }
        llmModel = llmModelRepository.save(llmModel);
        return ResponseEntity.created(new URI("/api/llm-models/" + llmModel.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, llmModel.getId().toString()))
            .body(llmModel);
    }

    /**
     * {@code PUT  /llm-models/:id} : Updates an existing llmModel.
     *
     * @param id the id of the llmModel to save.
     * @param llmModel the llmModel to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated llmModel,
     * or with status {@code 400 (Bad Request)} if the llmModel is not valid,
     * or with status {@code 500 (Internal Server Error)} if the llmModel couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<LlmModel> updateLlmModel(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody LlmModel llmModel
    ) throws URISyntaxException {
        LOG.debug("REST request to update LlmModel : {}, {}", id, llmModel);
        if (llmModel.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, llmModel.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!llmModelRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        llmModel = llmModelRepository.save(llmModel);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, llmModel.getId().toString()))
            .body(llmModel);
    }

    /**
     * {@code PATCH  /llm-models/:id} : Partial updates given fields of an existing llmModel, field will ignore if it is null
     *
     * @param id the id of the llmModel to save.
     * @param llmModel the llmModel to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated llmModel,
     * or with status {@code 400 (Bad Request)} if the llmModel is not valid,
     * or with status {@code 404 (Not Found)} if the llmModel is not found,
     * or with status {@code 500 (Internal Server Error)} if the llmModel couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<LlmModel> partialUpdateLlmModel(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody LlmModel llmModel
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update LlmModel partially : {}, {}", id, llmModel);
        if (llmModel.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, llmModel.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!llmModelRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<LlmModel> result = llmModelRepository
            .findById(llmModel.getId())
            .map(existingLlmModel -> {
                if (llmModel.getName() != null) {
                    existingLlmModel.setName(llmModel.getName());
                }
                if (llmModel.getProvider() != null) {
                    existingLlmModel.setProvider(llmModel.getProvider());
                }
                if (llmModel.getContextWindow() != null) {
                    existingLlmModel.setContextWindow(llmModel.getContextWindow());
                }
                if (llmModel.getActive() != null) {
                    existingLlmModel.setActive(llmModel.getActive());
                }

                return existingLlmModel;
            })
            .map(llmModelRepository::save);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, llmModel.getId().toString())
        );
    }

    /**
     * {@code GET  /llm-models} : get all the llmModels.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of llmModels in body.
     */
    @GetMapping("")
    public List<LlmModel> getAllLlmModels() {
        LOG.debug("REST request to get all LlmModels");
        return llmModelRepository.findAll();
    }

    /**
     * {@code GET  /llm-models/:id} : get the "id" llmModel.
     *
     * @param id the id of the llmModel to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the llmModel, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<LlmModel> getLlmModel(@PathVariable("id") Long id) {
        LOG.debug("REST request to get LlmModel : {}", id);
        Optional<LlmModel> llmModel = llmModelRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(llmModel);
    }

    /**
     * {@code DELETE  /llm-models/:id} : delete the "id" llmModel.
     *
     * @param id the id of the llmModel to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLlmModel(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete LlmModel : {}", id);
        llmModelRepository.deleteById(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
