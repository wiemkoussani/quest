import { ComponentFixture, TestBed } from '@angular/core/testing';

import { WorkEvolutionCalendarComponent } from './work-evolution-calendar.component';

describe('WorkEvolutionCalendarComponent', () => {
  let component: WorkEvolutionCalendarComponent;
  let fixture: ComponentFixture<WorkEvolutionCalendarComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [WorkEvolutionCalendarComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkEvolutionCalendarComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
