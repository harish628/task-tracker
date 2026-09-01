package com.harish.tasktracker;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.harish.tasktracker.model.Task;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createTask_thenFetchIt_returnsSameTask() throws Exception {
        Task task = new Task();
        task.setTitle("Set up Terraform VPC");
        task.setDescription("Public + private subnets, IGW, route tables");

        String response = mockMvc.perform(post("/api/tasks")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(task)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Set up Terraform VPC"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();

        Task created = objectMapper.readValue(response, Task.class);

        mockMvc.perform(get("/api/tasks/" + created.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Set up Terraform VPC"));
    }

    @Test
    void createTask_withBlankTitle_returns400() throws Exception {
        Task task = new Task();
        task.setTitle("");

        mockMvc.perform(post("/api/tasks")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(task)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTask_withUnknownId_returns404() throws Exception {
        mockMvc.perform(get("/api/tasks/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateTask_toDone_succeeds() throws Exception {
        Task task = new Task();
        task.setTitle("Write Dockerfile");

        String response = mockMvc.perform(post("/api/tasks")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(task)))
                .andReturn().getResponse().getContentAsString();
        Task created = objectMapper.readValue(response, Task.class);

        created.setStatus(Task.TaskStatus.DONE);

        mockMvc.perform(put("/api/tasks/" + created.getId())
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(created)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));
    }
}
