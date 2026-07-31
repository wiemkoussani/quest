import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ChecklistBadgeComponent } from './checklist-badge.component';

describe('ChecklistBadgeComponent', () => {
  let component: ChecklistBadgeComponent;
  let fixture: ComponentFixture<ChecklistBadgeComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ChecklistBadgeComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ChecklistBadgeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
