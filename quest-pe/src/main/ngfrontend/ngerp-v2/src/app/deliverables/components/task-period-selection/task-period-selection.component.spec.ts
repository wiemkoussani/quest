import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { TaskPeriodSelectionComponent } from './task-period-selection.component';

describe('TaskPeriodSelectionComponent', () => {
  let component: TaskPeriodSelectionComponent;
  let fixture: ComponentFixture<TaskPeriodSelectionComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [TaskPeriodSelectionComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TaskPeriodSelectionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
