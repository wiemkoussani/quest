import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddCustomWorkflowComponent } from './add-custom-workflow.component';

describe('AddCustomWorkflowComponent', () => {
  let component: AddCustomWorkflowComponent;
  let fixture: ComponentFixture<AddCustomWorkflowComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddCustomWorkflowComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddCustomWorkflowComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
