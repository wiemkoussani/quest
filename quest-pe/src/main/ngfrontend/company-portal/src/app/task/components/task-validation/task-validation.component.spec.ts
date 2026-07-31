import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { TaskValidationComponent } from './task-validation.component';

describe('TaskValidationComponent', () => {
  let component: TaskValidationComponent;
  let fixture: ComponentFixture<TaskValidationComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [TaskValidationComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TaskValidationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
