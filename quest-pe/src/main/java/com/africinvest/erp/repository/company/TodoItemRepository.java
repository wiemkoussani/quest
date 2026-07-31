package com.africinvest.erp.repository.company;

import com.africinvest.erp.domain.company.TodoItem;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;

public interface TodoItemRepository extends CrudRepository<TodoItem, Long>,
    RevisionRepository<TodoItem, Long, Integer> {

}
