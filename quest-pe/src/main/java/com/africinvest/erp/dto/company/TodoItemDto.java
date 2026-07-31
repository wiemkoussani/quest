package com.africinvest.erp.dto.company;

import com.africinvest.erp.domain.company.TodoItem;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TodoItemDto {

  private String action;

  private boolean done;

  private Integer id;

  @Deprecated
  public TodoItem toTodoItem() {
    TodoItem todoItem = new TodoItem();
    if (this.id != null) {
      todoItem.setId(this.id);
    }
    if (this.action != null) {
      todoItem.setAction(this.action);
    }
    todoItem.setDone(this.done);
    return todoItem;
  }
}
