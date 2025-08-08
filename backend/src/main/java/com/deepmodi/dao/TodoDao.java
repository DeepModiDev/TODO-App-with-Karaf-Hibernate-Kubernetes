package com.deepmodi.dao;

import com.deepmodi.models.Todo;

import java.util.List;

public interface TodoDao {
    List<Todo> findAll();
    Todo findById(Long id);
    Todo save(Todo todo);
    Todo update(Todo todo);
    void delete(Long id);
}
