import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { WorkflowSnapshotGraphComponent } from './workflow-snapshot-graph.component';

describe('WorkflowSnapshotGraphComponent', () => {
  let component: WorkflowSnapshotGraphComponent;
  let fixture: ComponentFixture<WorkflowSnapshotGraphComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [WorkflowSnapshotGraphComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkflowSnapshotGraphComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
