import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RepaymentDateComponent } from './repayment-date.component';

describe('RepaymentDateComponent', () => {
  let component: RepaymentDateComponent;
  let fixture: ComponentFixture<RepaymentDateComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [RepaymentDateComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(RepaymentDateComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
