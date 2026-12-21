package fr.revue.infrastructure.web.evaluation;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.revue.application.usecase.GetMetrics;
import fr.revue.domain.model.card.Metric;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class MetricControllerTest {

    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new MetricController(new GetMetrics()))
            .build();

    @Test
    void lists_every_metric() throws Exception {
        mockMvc.perform(get("/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(Metric.values().length));
    }

    @Test
    void exposes_the_fields_of_the_swagger_metric_schema() throws Exception {
        mockMvc.perform(get("/metrics"))
                .andExpect(jsonPath("$[0].code").value("TEST_COVERAGE"))
                .andExpect(jsonPath("$[0].label").value("Couverture de test"))
                .andExpect(jsonPath("$[0].unit").value("%"))
                .andExpect(jsonPath("$[0].comparison").value("AT_LEAST"));
    }

    @Test
    void exposes_the_at_most_comparison_of_the_other_metrics() throws Exception {
        mockMvc.perform(get("/metrics"))
                .andExpect(jsonPath("$[1].code").value("CYCLOMATIC_COMPLEXITY"))
                .andExpect(jsonPath("$[1].comparison").value("AT_MOST"));
    }
}
