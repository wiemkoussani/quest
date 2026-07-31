import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ChecklistsWindowComponent } from './checklists-window.component';

describe('ChecklistsWindowComponent', () => {
  let component: ChecklistsWindowComponent;
  let fixture: ComponentFixture<ChecklistsWindowComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ChecklistsWindowComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ChecklistsWindowComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
