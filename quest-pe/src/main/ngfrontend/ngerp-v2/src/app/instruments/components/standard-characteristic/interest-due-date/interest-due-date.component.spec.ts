import { ComponentFixture, TestBed } from '@angular/core/testing';

import { InterestDueDateComponent } from './interest-due-date.component';

describe('InterestDueDateComponent', () => {
  let component: InterestDueDateComponent;
  let fixture: ComponentFixture<InterestDueDateComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [InterestDueDateComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(InterestDueDateComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
