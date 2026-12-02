
package tn.isitcom.devops.service;

import tn.isitcom.devops.dto.TaskRequest;
import tn.isitcom.devops.exception.TaskNotFoundException;
import tn.isitcom.devops.model.Task;
import tn.isitcom.devops.model.TaskPriority;
import tn.isitcom.devops.model.TaskStatus;
import tn.isitcom.devops.repository.TaskRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Task> getAllTasks() {
        return repository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Task getTaskById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    public Task createTask(TaskRequest request) {

        Task task = new Task();

        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        task.setStatus(TaskStatus.TODO);

        TaskPriority priority = request.priority() == null
                ? TaskPriority.MEDIUM
                : request.priority();

        task.setPriority(priority);

        return repository.save(task);
    }

    public Task updateTask(Long id, TaskRequest request) {

        Task task = getTaskById(id);

        task.setTitle(request.title().trim());
        task.setDescription(request.description());

        if (request.priority() != null) {
            task.setPriority(request.priority());
        }

        return repository.save(task);
    }

    public Task updateTaskStatus(Long id, TaskStatus status) {

        Task task = getTaskById(id);

        task.setStatus(status);

        return repository.save(task);
    }

    public void deleteTask(Long id) {

        Task task = getTaskById(id);

        repository.delete(task);
    }
}
