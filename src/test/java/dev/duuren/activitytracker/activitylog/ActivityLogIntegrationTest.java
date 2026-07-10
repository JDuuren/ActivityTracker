package dev.duuren.activitytracker.activitylog;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ActivityLogIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Test
    void fullCrudLifecycleAgainstRealDatabase() throws Exception {
        ActivityLogRequest createRequest =
                new ActivityLogRequest(ActivityType.RUNNING, 30, 5.2, "Morning run");

        String createResponseJson = mockMvc.perform(post("/api/activity-logs")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getContentAsString();

        ActivityLogResponse created = objectMapper.readValue(createResponseJson, ActivityLogResponse.class);
        assertThat(created.id()).isNotNull();
        assertThat(created.loggedAt()).isEqualTo(LocalDate.now());
        assertThat(activityLogRepository.existsById(created.id())).isTrue();

        mockMvc.perform(get("/api/activity-logs/{id}", created.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activityType").value("RUNNING"))
                .andExpect(jsonPath("$.notes").value("Morning run"))
                .andExpect(jsonPath("$.loggedAt").value(LocalDate.now().toString()));

        mockMvc.perform(get("/api/activity-logs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        ActivityLogRequest updateRequest =
                new ActivityLogRequest(ActivityType.CYCLING, 45, 15.0, "Evening ride");
        mockMvc.perform(put("/api/activity-logs/{id}", created.id())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activityType").value("CYCLING"))
                .andExpect(jsonPath("$.notes").value("Evening ride"))
                .andExpect(jsonPath("$.loggedAt").value(LocalDate.now().toString()));

        ActivityLog updated = activityLogRepository.findById(created.id()).orElseThrow();
        assertThat(updated.getActivityType()).isEqualTo(ActivityType.CYCLING);
        assertThat(updated.getLoggedAt())
                .as("updating an activity log must not change when it was originally logged")
                .isEqualTo(created.loggedAt());

        mockMvc.perform(delete("/api/activity-logs/{id}", created.id()))
                .andExpect(status().isNoContent());

        assertThat(activityLogRepository.existsById(created.id())).isFalse();
    }

    @Test
    void createWithInvalidPayloadReturnsBadRequestAndPersistsNothing() throws Exception {
        String invalidJson = """
                {"activityType":"RUNNING","durationMinutes":-5}""";

        mockMvc.perform(post("/api/activity-logs")
                        .contentType("application/json")
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.durationMinutes").exists());

        assertThat(activityLogRepository.findAll()).isEmpty();
    }

    @Test
    void getByIdReturnsNotFoundForUnknownId() throws Exception {
        mockMvc.perform(get("/api/activity-logs/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Activity log not found with id: 999"));
    }

    @Test
    void updateReturnsNotFoundForUnknownId() throws Exception {
        ActivityLogRequest updateRequest =
                new ActivityLogRequest(ActivityType.WALKING, 20, null, null);

        mockMvc.perform(put("/api/activity-logs/{id}", 999L)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturnsNotFoundForUnknownId() throws Exception {
        mockMvc.perform(delete("/api/activity-logs/{id}", 999L))
                .andExpect(status().isNotFound());
    }
}
