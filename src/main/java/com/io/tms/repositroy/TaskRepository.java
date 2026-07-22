package com.io.tms.repositroy;

import com.io.tms.entity.Task;
import com.io.tms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Get all tasks of a user
    List<Task> findByUser(User user);

    // Get a task by id that belongs to a user
    Optional<Task> findByIdAndUser(Long id, User user);

}