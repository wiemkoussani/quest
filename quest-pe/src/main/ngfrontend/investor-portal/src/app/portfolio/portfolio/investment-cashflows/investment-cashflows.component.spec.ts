import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { InvestmentCashflowsComponent } from './investment-cashflows.component';

describe('InvestmentCashflowsComponent', () => {
  let component: InvestmentCashflowsComponent;
  let fixture: ComponentFixture<InvestmentCashflowsComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [InvestmentCashflowsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvestmentCashflowsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
