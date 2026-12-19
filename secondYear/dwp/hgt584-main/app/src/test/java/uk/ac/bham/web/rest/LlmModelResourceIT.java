package uk.ac.bham.web.rest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static uk.ac.bham.domain.LlmModelAsserts.*;
import static uk.ac.bham.web.rest.TestUtil.createUpdateProxyForBean;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import uk.ac.bham.IntegrationTest;
import uk.ac.bham.domain.LlmModel;
import uk.ac.bham.repository.LlmModelRepository;

/**
 * Integration tests for the {@link LlmModelResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class LlmModelResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_PROVIDER = "AAAAAAAAAA";
    private static final String UPDATED_PROVIDER = "BBBBBBBBBB";

    private static final Integer DEFAULT_CONTEXT_WINDOW = 1;
    private static final Integer UPDATED_CONTEXT_WINDOW = 2;

    private static final Boolean DEFAULT_ACTIVE = false;
    private static final Boolean UPDATED_ACTIVE = true;

    private static final String ENTITY_API_URL = "/api/llm-models";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private LlmModelRepository llmModelRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restLlmModelMockMvc;

    private LlmModel llmModel;

    private LlmModel insertedLlmModel;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LlmModel createEntity() {
        return new LlmModel().name(DEFAULT_NAME).provider(DEFAULT_PROVIDER).contextWindow(DEFAULT_CONTEXT_WINDOW).active(DEFAULT_ACTIVE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static LlmModel createUpdatedEntity() {
        return new LlmModel().name(UPDATED_NAME).provider(UPDATED_PROVIDER).contextWindow(UPDATED_CONTEXT_WINDOW).active(UPDATED_ACTIVE);
    }

    @BeforeEach
    public void initTest() {
        llmModel = createEntity();
    }

    @AfterEach
    public void cleanup() {
        if (insertedLlmModel != null) {
            llmModelRepository.delete(insertedLlmModel);
            insertedLlmModel = null;
        }
    }

    @Test
    @Transactional
    void createLlmModel() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the LlmModel
        var returnedLlmModel = om.readValue(
            restLlmModelMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(llmModel)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            LlmModel.class
        );

        // Validate the LlmModel in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertLlmModelUpdatableFieldsEquals(returnedLlmModel, getPersistedLlmModel(returnedLlmModel));

        insertedLlmModel = returnedLlmModel;
    }

    @Test
    @Transactional
    void createLlmModelWithExistingId() throws Exception {
        // Create the LlmModel with an existing ID
        llmModel.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restLlmModelMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(llmModel)))
            .andExpect(status().isBadRequest());

        // Validate the LlmModel in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        llmModel.setName(null);

        // Create the LlmModel, which fails.

        restLlmModelMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(llmModel)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkProviderIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        llmModel.setProvider(null);

        // Create the LlmModel, which fails.

        restLlmModelMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(llmModel)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkContextWindowIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        llmModel.setContextWindow(null);

        // Create the LlmModel, which fails.

        restLlmModelMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(llmModel)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkActiveIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        llmModel.setActive(null);

        // Create the LlmModel, which fails.

        restLlmModelMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(llmModel)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllLlmModels() throws Exception {
        // Initialize the database
        insertedLlmModel = llmModelRepository.saveAndFlush(llmModel);

        // Get all the llmModelList
        restLlmModelMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(llmModel.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].provider").value(hasItem(DEFAULT_PROVIDER)))
            .andExpect(jsonPath("$.[*].contextWindow").value(hasItem(DEFAULT_CONTEXT_WINDOW)))
            .andExpect(jsonPath("$.[*].active").value(hasItem(DEFAULT_ACTIVE.booleanValue())));
    }

    @Test
    @Transactional
    void getLlmModel() throws Exception {
        // Initialize the database
        insertedLlmModel = llmModelRepository.saveAndFlush(llmModel);

        // Get the llmModel
        restLlmModelMockMvc
            .perform(get(ENTITY_API_URL_ID, llmModel.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(llmModel.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.provider").value(DEFAULT_PROVIDER))
            .andExpect(jsonPath("$.contextWindow").value(DEFAULT_CONTEXT_WINDOW))
            .andExpect(jsonPath("$.active").value(DEFAULT_ACTIVE.booleanValue()));
    }

    @Test
    @Transactional
    void getNonExistingLlmModel() throws Exception {
        // Get the llmModel
        restLlmModelMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingLlmModel() throws Exception {
        // Initialize the database
        insertedLlmModel = llmModelRepository.saveAndFlush(llmModel);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the llmModel
        LlmModel updatedLlmModel = llmModelRepository.findById(llmModel.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedLlmModel are not directly saved in db
        em.detach(updatedLlmModel);
        updatedLlmModel.name(UPDATED_NAME).provider(UPDATED_PROVIDER).contextWindow(UPDATED_CONTEXT_WINDOW).active(UPDATED_ACTIVE);

        restLlmModelMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedLlmModel.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedLlmModel))
            )
            .andExpect(status().isOk());

        // Validate the LlmModel in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedLlmModelToMatchAllProperties(updatedLlmModel);
    }

    @Test
    @Transactional
    void putNonExistingLlmModel() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        llmModel.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLlmModelMockMvc
            .perform(
                put(ENTITY_API_URL_ID, llmModel.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(llmModel))
            )
            .andExpect(status().isBadRequest());

        // Validate the LlmModel in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchLlmModel() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        llmModel.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLlmModelMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(llmModel))
            )
            .andExpect(status().isBadRequest());

        // Validate the LlmModel in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamLlmModel() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        llmModel.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLlmModelMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(llmModel)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LlmModel in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateLlmModelWithPatch() throws Exception {
        // Initialize the database
        insertedLlmModel = llmModelRepository.saveAndFlush(llmModel);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the llmModel using partial update
        LlmModel partialUpdatedLlmModel = new LlmModel();
        partialUpdatedLlmModel.setId(llmModel.getId());

        partialUpdatedLlmModel.name(UPDATED_NAME).contextWindow(UPDATED_CONTEXT_WINDOW).active(UPDATED_ACTIVE);

        restLlmModelMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLlmModel.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLlmModel))
            )
            .andExpect(status().isOk());

        // Validate the LlmModel in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLlmModelUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedLlmModel, llmModel), getPersistedLlmModel(llmModel));
    }

    @Test
    @Transactional
    void fullUpdateLlmModelWithPatch() throws Exception {
        // Initialize the database
        insertedLlmModel = llmModelRepository.saveAndFlush(llmModel);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the llmModel using partial update
        LlmModel partialUpdatedLlmModel = new LlmModel();
        partialUpdatedLlmModel.setId(llmModel.getId());

        partialUpdatedLlmModel.name(UPDATED_NAME).provider(UPDATED_PROVIDER).contextWindow(UPDATED_CONTEXT_WINDOW).active(UPDATED_ACTIVE);

        restLlmModelMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedLlmModel.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedLlmModel))
            )
            .andExpect(status().isOk());

        // Validate the LlmModel in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertLlmModelUpdatableFieldsEquals(partialUpdatedLlmModel, getPersistedLlmModel(partialUpdatedLlmModel));
    }

    @Test
    @Transactional
    void patchNonExistingLlmModel() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        llmModel.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restLlmModelMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, llmModel.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(llmModel))
            )
            .andExpect(status().isBadRequest());

        // Validate the LlmModel in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchLlmModel() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        llmModel.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLlmModelMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(llmModel))
            )
            .andExpect(status().isBadRequest());

        // Validate the LlmModel in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamLlmModel() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        llmModel.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restLlmModelMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(llmModel)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the LlmModel in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteLlmModel() throws Exception {
        // Initialize the database
        insertedLlmModel = llmModelRepository.saveAndFlush(llmModel);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the llmModel
        restLlmModelMockMvc
            .perform(delete(ENTITY_API_URL_ID, llmModel.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return llmModelRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected LlmModel getPersistedLlmModel(LlmModel llmModel) {
        return llmModelRepository.findById(llmModel.getId()).orElseThrow();
    }

    protected void assertPersistedLlmModelToMatchAllProperties(LlmModel expectedLlmModel) {
        assertLlmModelAllPropertiesEquals(expectedLlmModel, getPersistedLlmModel(expectedLlmModel));
    }

    protected void assertPersistedLlmModelToMatchUpdatableProperties(LlmModel expectedLlmModel) {
        assertLlmModelAllUpdatablePropertiesEquals(expectedLlmModel, getPersistedLlmModel(expectedLlmModel));
    }
}
