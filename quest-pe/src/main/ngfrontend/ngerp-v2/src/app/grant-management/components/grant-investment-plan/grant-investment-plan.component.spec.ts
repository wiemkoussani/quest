import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantInvestmentPlanComponent } from './grant-investment-plan.component';

describe('GrantInvestmentPlanComponent', () => {
  let component: GrantInvestmentPlanComponent;
  let fixture: ComponentFixture<GrantInvestmentPlanComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantInvestmentPlanComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantInvestmentPlanComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
