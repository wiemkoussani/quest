import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { BankingFinancialSectorComponent } from './banking-financial-sector.component';

describe('BankingFinancialSectorComponent', () => {
  let component: BankingFinancialSectorComponent;
  let fixture: ComponentFixture<BankingFinancialSectorComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [BankingFinancialSectorComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BankingFinancialSectorComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
