import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { InsuranceFinancialSectorComponent } from './insurance-financial-sector.component';

describe('InsuranceFinancialSectorComponent', () => {
  let component: InsuranceFinancialSectorComponent;
  let fixture: ComponentFixture<InsuranceFinancialSectorComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [InsuranceFinancialSectorComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InsuranceFinancialSectorComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
