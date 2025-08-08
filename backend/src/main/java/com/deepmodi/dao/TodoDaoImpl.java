package com.deepmodi.dao;

import com.deepmodi.models.Todo;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TodoDaoImpl implements TodoDao {

    private DataSource dataSource;

    public void setDataSource(DataSource dataSource) {
        this.dataSource = dataSource;
        initializeDatabase();
    }

    private void initializeDatabase(){
        try(Connection conn = dataSource.getConnection()){
            String createTable = "CREATE TABLE IF NOT EXISTS todos(" +
                    "id SERIAL PRIMARY KEY, "+
                    "title VARCHAR(255) NOT NULL, " +
                    "completed BOOLEAN DEFAULT FALSE)";

            try(PreparedStatement stmt = conn.prepareStatement(createTable)){
                stmt.execute();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database.",e);
        }
    }

    @Override
    public List<Todo> findAll() {
        List<Todo> todos = new ArrayList<>();
        try(Connection connection = dataSource.getConnection()){
            String sql = "SELECT id, title, completed FROM todos ORDER BY id";
            try(PreparedStatement stmt = connection.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()){
                while(rs.next()){
                    todos.add(new Todo(
                            rs.getLong("id"),
                            rs.getString("title"),
                            rs.getBoolean("completed")
                    ));
                }
            }
        }catch (SQLException e){
            throw new RuntimeException("Failed to find all todos", e);
        }
        return todos;
    }

    @Override
    public Todo findById(Long id) {
        Todo todo = null;
        try(Connection connection = dataSource.getConnection()){
            String sql = "SELECT id, title, completed FROM todos WHERE id = ?";
            try(PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, id);
                try(ResultSet rs = statement.executeQuery()) {
                    if(rs.next()){
                        todo = new Todo(
                                rs.getLong("id"),
                                rs.getString("title"),
                                rs.getBoolean("completed")
                        );
                    }
                }
            }
        }catch (SQLException e){
            throw new RuntimeException("Failed to find todo by id: "+id, e);
        }

        return todo;
    }

    @Override
    public Todo save(Todo todo) {
        try(Connection connection = dataSource.getConnection()){
            String sql = "INSERT INTO todos (title, completed) VALUES (?, ?) RETURNING id;";
            try(PreparedStatement statement = connection.prepareStatement(sql)){
                statement.setString(1, todo.getTitle());
                statement.setBoolean(2, todo.isCompleted());
                try(ResultSet rs = statement.executeQuery()) {
                    if(rs.next()){
                        todo.setId(rs.getLong("id"));
                    }
                }
            }
        }catch (SQLException e){
            throw new RuntimeException("Failed to save todo.", e);
        }

        return todo;
    }

    @Override
    public Todo update(Todo todo) {
        try(Connection connection = dataSource.getConnection()){
            String sql = "UPDATE todos SET title = ?, completed = ? WHERE id = ?";
            try(PreparedStatement statement = connection.prepareStatement(sql)){
                statement.setString(1, todo.getTitle());
                statement.setBoolean(2, todo.isCompleted());
                statement.setLong(3, todo.getId());
                statement.executeUpdate();
            }
        }catch (SQLException e){
            throw new RuntimeException("Failed to update todo", e);
        }

        return todo;
    }

    @Override
    public void delete(Long id) {
        try(Connection connection = dataSource.getConnection()){
            String sql = "DELETE FROM todos WHERE id = ?";
            try(PreparedStatement statement = connection.prepareStatement(sql)){
                statement.setLong(1, id);
                statement.executeUpdate();
            }
        }catch (SQLException e){
            throw new RuntimeException("Failed to delete todo.", e);
        }
    }
}
