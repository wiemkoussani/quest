import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ProcessValidateStepTaskComponent } from './process-validate-step-task.component';

describe('ProcessValidateStepTaskComponent', () => {
  let component: ProcessValidateStepTaskComponent;
  let fixture: ComponentFixture<ProcessValidateStepTaskComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ProcessValidateStepTaskComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProcessValidateStepTaskComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
