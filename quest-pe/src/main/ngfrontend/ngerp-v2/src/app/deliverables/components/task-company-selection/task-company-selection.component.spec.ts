import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { TaskCompanySelectionComponent } from './task-company-selection.component';

describe('TaskCompanySelectionComponent', () => {
  let component: TaskCompanySelectionComponent;
  let fixture: ComponentFixture<TaskCompanySelectionComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [TaskCompanySelectionComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TaskCompanySelectionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
