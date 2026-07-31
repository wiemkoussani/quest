import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ChecklistSelectionComponent } from './checklist-selection.component';

describe('ChecklistSelectionComponent', () => {
  let component: ChecklistSelectionComponent;
  let fixture: ComponentFixture<ChecklistSelectionComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ChecklistSelectionComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ChecklistSelectionComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
