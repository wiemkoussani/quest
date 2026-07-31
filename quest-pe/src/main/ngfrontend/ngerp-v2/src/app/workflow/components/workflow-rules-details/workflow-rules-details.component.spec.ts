import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { WorkflowRulesDetailsComponent } from './workflow-rules-details.component';

describe('WorkflowRulesDetailsComponent', () => {
  let component: WorkflowRulesDetailsComponent;
  let fixture: ComponentFixture<WorkflowRulesDetailsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [WorkflowRulesDetailsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkflowRulesDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
