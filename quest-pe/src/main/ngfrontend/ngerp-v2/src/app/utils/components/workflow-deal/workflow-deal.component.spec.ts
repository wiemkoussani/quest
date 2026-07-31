import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { WorkflowDealComponent } from './workflow-deal.component';

describe('WorkflowDealComponent', () => {
  let component: WorkflowDealComponent;
  let fixture: ComponentFixture<WorkflowDealComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [WorkflowDealComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkflowDealComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
