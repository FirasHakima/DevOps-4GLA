
package tn.isitcom.devops.integration;

import tn.isitcom.devops.model.Task;
import tn.isitcom.devops.model.TaskPriority;
import tn.isitcom.devops.model.TaskStatus;
import tn.isitcom.devops.repository.TaskRepository;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class TaskRepositoryIT {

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
    private TaskRepository repository;

    @Test
    void shouldSaveAndRetrieveTask() {

        Task task = new Task();

        task.setTitle("Integration Test");
        task.setDescription("Testing PostgreSQL");
        task.setStatus(TaskStatus.TODO);
        task.setPriority(TaskPriority.HIGH);

        Task saved = repository.saveAndFlush(task);

        assertNotNull(saved.getId());

        Optional<Task> retrieved = repository.findById(saved.getId());

        assertTrue(retrieved.isPresent());
        assertEquals("Integration Test", retrieved.get().getTitle());
        assertEquals(TaskPriority.HIGH, retrieved.get().getPriority());
        assertNotNull(retrieved.get().getCreatedAt());
    }
}
