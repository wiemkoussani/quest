import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { WorkflowPreviewComponent } from './workflow-preview.component';

describe('WorkflowPreviewComponent', () => {
  let component: WorkflowPreviewComponent;
  let fixture: ComponentFixture<WorkflowPreviewComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [WorkflowPreviewComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkflowPreviewComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
