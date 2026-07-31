import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { TasksHistoryComponent } from './tasks-history.component';

describe('TasksHistoryComponent', () => {
  let component: TasksHistoryComponent;
  let fixture: ComponentFixture<TasksHistoryComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [TasksHistoryComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TasksHistoryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
