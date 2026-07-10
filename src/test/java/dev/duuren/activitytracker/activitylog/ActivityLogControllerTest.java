package dev.duuren.activitytracker.activitylog;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ActivityLogController.class)
class ActivityLogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ActivityLogService activityLogService;

    private static final LocalDate LOGGED_AT = LocalDate.of(2026, 7, 9);

    @Test
    void createReturnsCreatedWithLocationHeaderAndBody() throws Exception {
        ActivityLogRequest request = new ActivityLogRequest(ActivityType.RUNNING, 30, 5.2, "Morning run");
        ActivityLogResponse response = new ActivityLogResponse(1L, ActivityType.RUNNING, 30, 5.2, LOGGED_AT, "Morning run");
        given(activityLogService.create(any(ActivityLogRequest.class))).willReturn(response);

        mockMvc.perform(post("/api/activity-logs")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/activity-logs/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.activityType").value("RUNNING"))
                .andExpect(jsonPath("$.notes").value("Morning run"));
    }

    @Test
    void createWithInvalidBodyReturnsBadRequestAndSkipsService() throws Exception {
        String invalidJson = """
                {"activityType":"RUNNING","durationMinutes":-5}""";

        mockMvc.perform(post("/api/activity-logs")
                        .contentType("application/json")
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.durationMinutes").exists());

        verify(activityLogService, never()).create(any());
    }

    @Test
    void getByIdReturnsActivityLog() throws Exception {
        ActivityLogResponse response = new ActivityLogResponse(1L, ActivityType.CYCLING, 45, 15.0, LOGGED_AT, null);
        given(activityLogService.getById(1L)).willReturn(response);

        mockMvc.perform(get("/api/activity-logs/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activityType").value("CYCLING"))
                .andExpect(jsonPath("$.durationMinutes").value(45));
    }

    @Test
    void getByIdReturnsNotFoundWhenMissing() throws Exception {
        given(activityLogService.getById(999L)).willThrow(new ActivityLogNotFoundException(999L));

        mockMvc.perform(get("/api/activity-logs/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Activity log not found with id: 999"));
    }

    @Test
    void getAllReturnsEveryActivityLog() throws Exception {
        List<ActivityLogResponse> responses = List.of(
                new ActivityLogResponse(1L, ActivityType.RUNNING, 30, 5.0, LOGGED_AT, null),
                new ActivityLogResponse(2L, ActivityType.SWIMMING, 40, 1.5, LOGGED_AT, null));
        given(activityLogService.getAll()).willReturn(responses);

        mockMvc.perform(get("/api/activity-logs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].activityType").value("RUNNING"))
                .andExpect(jsonPath("$[1].activityType").value("SWIMMING"));
    }

    @Test
    void updateReturnsUpdatedActivityLog() throws Exception {
        ActivityLogRequest request = new ActivityLogRequest(ActivityType.CYCLING, 45, 15.0, "Evening ride");
        ActivityLogResponse response = new ActivityLogResponse(1L, ActivityType.CYCLING, 45, 15.0, LOGGED_AT, "Evening ride");
        given(activityLogService.update(eq(1L), any(ActivityLogRequest.class))).willReturn(response);

        mockMvc.perform(put("/api/activity-logs/{id}", 1L)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activityType").value("CYCLING"))
                .andExpect(jsonPath("$.notes").value("Evening ride"));
    }

    @Test
    void updateReturnsNotFoundWhenMissing() throws Exception {
        ActivityLogRequest request = new ActivityLogRequest(ActivityType.CYCLING, 45, 15.0, null);
        given(activityLogService.update(eq(999L), any(ActivityLogRequest.class)))
                .willThrow(new ActivityLogNotFoundException(999L));

        mockMvc.perform(put("/api/activity-logs/{id}", 999L)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateWithInvalidBodyReturnsBadRequest() throws Exception {
        String invalidJson = """
                {"activityType":null,"durationMinutes":10}""";

        mockMvc.perform(put("/api/activity-logs/{id}", 1L)
                        .contentType("application/json")
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.activityType").exists());

        verify(activityLogService, never()).update(any(), any());
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/activity-logs/{id}", 1L))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(activityLogService).delete(1L);
    }

    @Test
    void deleteReturnsNotFoundWhenMissing() throws Exception {
        org.mockito.Mockito.doThrow(new ActivityLogNotFoundException(999L))
                .when(activityLogService).delete(999L);

        mockMvc.perform(delete("/api/activity-logs/{id}", 999L))
                .andExpect(status().isNotFound());
    }
}
