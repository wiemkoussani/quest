import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { TaskWizardStepperComponent } from './task-wizard-stepper.component';

describe('TaskWizardStepperComponent', () => {
  let component: TaskWizardStepperComponent;
  let fixture: ComponentFixture<TaskWizardStepperComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [TaskWizardStepperComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TaskWizardStepperComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
