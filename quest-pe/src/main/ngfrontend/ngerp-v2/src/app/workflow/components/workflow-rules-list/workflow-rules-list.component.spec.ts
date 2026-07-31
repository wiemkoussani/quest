import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { WorkflowRulesListComponent } from './workflow-rules-list.component';

describe('WorkflowRulesListComponent', () => {
  let component: WorkflowRulesListComponent;
  let fixture: ComponentFixture<WorkflowRulesListComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [WorkflowRulesListComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkflowRulesListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
