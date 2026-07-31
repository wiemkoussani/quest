import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { EditWorkflowVersionLabelComponent } from './edit-workflow-version-label.component';

describe('EditWorkflowVersionLabelComponent', () => {
  let component: EditWorkflowVersionLabelComponent;
  let fixture: ComponentFixture<EditWorkflowVersionLabelComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [EditWorkflowVersionLabelComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EditWorkflowVersionLabelComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
