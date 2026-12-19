package uk.ac.bham.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static uk.ac.bham.domain.LlmModelTestSamples.*;

import org.junit.jupiter.api.Test;
import uk.ac.bham.web.rest.TestUtil;

class LlmModelTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(LlmModel.class);
        LlmModel llmModel1 = getLlmModelSample1();
        LlmModel llmModel2 = new LlmModel();
        assertThat(llmModel1).isNotEqualTo(llmModel2);

        llmModel2.setId(llmModel1.getId());
        assertThat(llmModel1).isEqualTo(llmModel2);

        llmModel2 = getLlmModelSample2();
        assertThat(llmModel1).isNotEqualTo(llmModel2);
    }
}
