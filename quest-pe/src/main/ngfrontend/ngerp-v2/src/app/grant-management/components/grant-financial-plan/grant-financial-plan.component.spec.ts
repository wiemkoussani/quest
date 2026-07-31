import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantFinancialPlanComponent } from './grant-financial-plan.component';

describe('GrantFinancialPlanComponent', () => {
  let component: GrantFinancialPlanComponent;
  let fixture: ComponentFixture<GrantFinancialPlanComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantFinancialPlanComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantFinancialPlanComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
