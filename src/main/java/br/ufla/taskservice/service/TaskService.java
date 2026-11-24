package br.ufla.taskservice.service;

import br.ufla.taskservice.model.Task;
import br.ufla.taskservice.model.TaskRequest;
import br.ufla.taskservice.model.TaskStatus;
import br.ufla.taskservice.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Task create(TaskRequest request) {
        Task task = new Task(
                repository.nextId(),
                request.title().trim(),
                request.description(),
                TaskStatus.PENDENTE,
                Instant.now()
        );
        return repository.save(task);
    }

    public List<Task> list(TaskStatus status) {
        List<Task> all = repository.findAll();
        if (status == null) {
            return all;
        }
        return all.stream().filter(t -> t.status() == status).toList();
    }

    public Task get(Long id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    public Task update(Long id, TaskRequest request) {
        Task updated = get(id).withContent(request.title().trim(), request.description());
        return repository.save(updated);
    }

    public Task changeStatus(Long id, TaskStatus status) {
        Task current = get(id);
        if (current.status() == TaskStatus.CONCLUIDA && status != TaskStatus.CONCLUIDA) {
            throw new IllegalStateException("Uma tarefa concluída não pode ser reaberta");
        }
        return repository.save(current.withStatus(status));
    }

    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new TaskNotFoundException(id);
        }
    }
}
