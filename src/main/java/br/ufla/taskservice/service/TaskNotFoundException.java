package br.ufla.taskservice.service;

public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(Long id) {
        super("Tarefa " + id + " não encontrada");
    }
}
