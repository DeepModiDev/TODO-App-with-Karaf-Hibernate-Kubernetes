package com.deepmodi.service;

import com.deepmodi.models.Todo;

import java.util.List;

public interface TodoService {
    List<Todo> getAllTodos();
    Todo getTodoById(Long id);
    Todo createTodo(String title);
    Todo updateTodo(Long id, String title, boolean completed);
    void deleteTodo(Long id);
}
