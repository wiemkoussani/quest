import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MissionExpenseReportComponent } from './mission-expense-report.component';

describe('MissionExpenseReportComponent', () => {
  let component: MissionExpenseReportComponent;
  let fixture: ComponentFixture<MissionExpenseReportComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MissionExpenseReportComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MissionExpenseReportComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
