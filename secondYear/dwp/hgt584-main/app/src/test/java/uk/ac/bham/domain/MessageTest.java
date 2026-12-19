package uk.ac.bham.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static uk.ac.bham.domain.ConversationTestSamples.*;
import static uk.ac.bham.domain.MessageTestSamples.*;

import org.junit.jupiter.api.Test;
import uk.ac.bham.web.rest.TestUtil;

class MessageTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Message.class);
        Message message1 = getMessageSample1();
        Message message2 = new Message();
        assertThat(message1).isNotEqualTo(message2);

        message2.setId(message1.getId());
        assertThat(message1).isEqualTo(message2);

        message2 = getMessageSample2();
        assertThat(message1).isNotEqualTo(message2);
    }

    @Test
    void conversationTest() {
        Message message = getMessageRandomSampleGenerator();
        Conversation conversationBack = getConversationRandomSampleGenerator();

        message.setConversation(conversationBack);
        assertThat(message.getConversation()).isEqualTo(conversationBack);

        message.conversation(null);
        assertThat(message.getConversation()).isNull();
    }
}
