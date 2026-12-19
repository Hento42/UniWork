package uk.ac.bham.web.rest;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.bham.domain.LlmModel;
import uk.ac.bham.repository.LlmModelRepository;

/**
 * REST controller for the models anyone may see, with no login.
 */
@RestController
@RequestMapping("/api/public/llm-models")
public class PublicLlmModelResource {

    private final LlmModelRepository llmModelRepository;

    public PublicLlmModelResource(LlmModelRepository llmModelRepository) {
        this.llmModelRepository = llmModelRepository;
    }

    @GetMapping("")
    public List<LlmModel> getActiveModels() {
        return llmModelRepository.findByActiveTrueOrderByNameAsc();
    }
}