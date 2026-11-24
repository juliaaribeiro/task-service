package br.ufla.taskservice;

import br.ufla.taskservice.model.Task;
import br.ufla.taskservice.model.TaskRequest;
import br.ufla.taskservice.model.TaskStatus;
import br.ufla.taskservice.repository.TaskRepository;
import br.ufla.taskservice.service.TaskNotFoundException;
import br.ufla.taskservice.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Testes unitários da regra de negócio (sem subir o Spring). */
class TaskServiceTest {

    private TaskService service;

    @BeforeEach
    void setUp() {
        service = new TaskService(new TaskRepository());
    }

    @Test
    void criaTarefaComStatusPendente() {
        Task task = service.create(new TaskRequest("  Estudar Kubernetes  ", "ler a documentação"));

        assertThat(task.id()).isEqualTo(1L);
        assertThat(task.title()).isEqualTo("Estudar Kubernetes");
        assertThat(task.status()).isEqualTo(TaskStatus.PENDENTE);
        assertThat(task.createdAt()).isNotNull();
    }

    @Test
    void listaFiltrandoPorStatus() {
        Task a = service.create(new TaskRequest("A", null));
        service.create(new TaskRequest("B", null));
        service.changeStatus(a.id(), TaskStatus.CONCLUIDA);

        assertThat(service.list(null)).hasSize(2);
        assertThat(service.list(TaskStatus.CONCLUIDA)).extracting(Task::title).containsExactly("A");
        assertThat(service.list(TaskStatus.PENDENTE)).extracting(Task::title).containsExactly("B");
    }

    @Test
    void atualizaTituloEDescricao() {
        Task t = service.create(new TaskRequest("Antigo", "x"));
        Task updated = service.update(t.id(), new TaskRequest("Novo", "y"));

        assertThat(updated.title()).isEqualTo("Novo");
        assertThat(updated.description()).isEqualTo("y");
        assertThat(updated.status()).isEqualTo(TaskStatus.PENDENTE);
    }

    @Test
    void naoPermiteReabrirTarefaConcluida() {
        Task t = service.create(new TaskRequest("Entregar trabalho", null));
        service.changeStatus(t.id(), TaskStatus.CONCLUIDA);

        assertThatThrownBy(() -> service.changeStatus(t.id(), TaskStatus.PENDENTE))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void erroAoBuscarOuRemoverTarefaInexistente() {
        assertThatThrownBy(() -> service.get(99L)).isInstanceOf(TaskNotFoundException.class);
        assertThatThrownBy(() -> service.delete(99L)).isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void removeTarefa() {
        Task t = service.create(new TaskRequest("Remover", null));
        service.delete(t.id());

        assertThat(service.list(null)).isEmpty();
    }
}
