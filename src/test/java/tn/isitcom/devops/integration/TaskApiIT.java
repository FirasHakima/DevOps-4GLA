
package tn.isitcom.devops.integration;

import tn.isitcom.devops.dto.TaskRequest;
import tn.isitcom.devops.model.Task;
import tn.isitcom.devops.model.TaskPriority;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class TaskApiIT {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("tasksdb")
                    .withUsername("taskuser")
                    .withPassword("testpass");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {

        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void shouldCreateTask() {

        TaskRequest request = new TaskRequest(
                "Build CI pipeline",
                "Create Jenkins pipeline",
                TaskPriority.HIGH
        );

        ResponseEntity<Task> response = restTemplate.postForEntity(
                "/api/tasks",
                request,
                Task.class
        );

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getId());
        assertEquals("Build CI pipeline", response.getBody().getTitle());
    }

    @Test
    void shouldReturnNotFoundForUnknownTask() {

        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/tasks/999999",
                String.class
        );

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void shouldRejectInvalidTask() {

        TaskRequest request = new TaskRequest(
                "   ",
                "Invalid task",
                TaskPriority.HIGH
        );

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/tasks",
                request,
                String.class
        );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
