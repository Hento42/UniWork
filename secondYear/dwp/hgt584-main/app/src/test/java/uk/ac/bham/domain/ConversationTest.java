package uk.ac.bham.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static uk.ac.bham.domain.ConversationTestSamples.*;
import static uk.ac.bham.domain.LlmModelTestSamples.*;

import org.junit.jupiter.api.Test;
import uk.ac.bham.web.rest.TestUtil;

class ConversationTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Conversation.class);
        Conversation conversation1 = getConversationSample1();
        Conversation conversation2 = new Conversation();
        assertThat(conversation1).isNotEqualTo(conversation2);

        conversation2.setId(conversation1.getId());
        assertThat(conversation1).isEqualTo(conversation2);

        conversation2 = getConversationSample2();
        assertThat(conversation1).isNotEqualTo(conversation2);
    }

    @Test
    void modelTest() {
        Conversation conversation = getConversationRandomSampleGenerator();
        LlmModel llmModelBack = getLlmModelRandomSampleGenerator();

        conversation.setModel(llmModelBack);
        assertThat(conversation.getModel()).isEqualTo(llmModelBack);

        conversation.model(null);
        assertThat(conversation.getModel()).isNull();
    }
}
