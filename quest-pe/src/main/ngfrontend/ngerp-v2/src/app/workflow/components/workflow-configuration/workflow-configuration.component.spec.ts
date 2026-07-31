import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { WorkflowConfigurationComponent } from './workflow-configuration.component';

describe('WorkflowConfigurationComponent', () => {
  let component: WorkflowConfigurationComponent;
  let fixture: ComponentFixture<WorkflowConfigurationComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [WorkflowConfigurationComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkflowConfigurationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
