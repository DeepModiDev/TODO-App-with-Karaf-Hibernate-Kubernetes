package com.deepmodi.service;

import com.deepmodi.dao.TodoDao;
import com.deepmodi.models.Todo;

import java.util.List;

public class TodoServiceImpl implements TodoService {

    private TodoDao todoDao;

    public void setTodoDao(TodoDao todoDao){
        this.todoDao = todoDao;
    }

    @Override
    public List<Todo> getAllTodos() {
        return todoDao.findAll();
    }

    @Override
    public Todo getTodoById(Long id) {
        return todoDao.findById(id);
    }

    @Override
    public Todo createTodo(String title) {
        Todo todo = new Todo(title,false);
        return todoDao.save(todo);
    }

    @Override
    public Todo updateTodo(Long id, String title, boolean completed) {
        Todo todo = todoDao.findById(id);
        if(todo != null){
            todo.setTitle(title);
            todo.setCompleted(completed);
            return todoDao.update(todo);
        }
        return null;
    }

    @Override
    public void deleteTodo(Long id) {
        todoDao.delete(id);
    }
}
