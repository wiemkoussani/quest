import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { TaskValidationParamsComponent } from './task-validation-params.component';

describe('TaskValidationParamsComponent', () => {
  let component: TaskValidationParamsComponent;
  let fixture: ComponentFixture<TaskValidationParamsComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [TaskValidationParamsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TaskValidationParamsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
