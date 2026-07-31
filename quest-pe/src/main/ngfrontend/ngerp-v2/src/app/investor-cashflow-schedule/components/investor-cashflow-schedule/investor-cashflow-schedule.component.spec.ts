import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { InvestorCashflowScheduleComponent } from './investor-cashflow-schedule.component';

describe('InvestorCashflowScheduleComponent', () => {
  let component: InvestorCashflowScheduleComponent;
  let fixture: ComponentFixture<InvestorCashflowScheduleComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [InvestorCashflowScheduleComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvestorCashflowScheduleComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
