import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { DeliverableTasksPreValidationComponent } from './deliverable-tasks-pre-validation.component';

describe('DeliverableTasksPreValidationComponent', () => {
  let component: DeliverableTasksPreValidationComponent;
  let fixture: ComponentFixture<DeliverableTasksPreValidationComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [DeliverableTasksPreValidationComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DeliverableTasksPreValidationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
