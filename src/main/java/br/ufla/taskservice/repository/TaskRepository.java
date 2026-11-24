package br.ufla.taskservice.repository;

import br.ufla.taskservice.model.Task;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Repositório em memória. Mantém o microsserviço sem dependências externas
 * (banco de dados), o que simplifica o pipeline e o deploy.
 */
@Repository
public class TaskRepository {

    private final Map<Long, Task> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public long nextId() {
        return sequence.incrementAndGet();
    }

    public Task save(Task task) {
        storage.put(task.id(), task);
        return task;
    }

    public Optional<Task> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    public List<Task> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparing(Task::id))
                .toList();
    }

    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    public void deleteAll() {
        storage.clear();
        sequence.set(0);
    }
}
