import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { DeliverableTasksValidationComponent } from './deliverable-tasks-validation.component';

describe('DeliverableTasksValidationComponent', () => {
  let component: DeliverableTasksValidationComponent;
  let fixture: ComponentFixture<DeliverableTasksValidationComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [DeliverableTasksValidationComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DeliverableTasksValidationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
