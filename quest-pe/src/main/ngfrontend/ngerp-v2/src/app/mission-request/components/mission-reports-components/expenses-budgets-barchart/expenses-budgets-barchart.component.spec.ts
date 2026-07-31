import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ExpensesBudgetsBarchartComponent } from './expenses-budgets-barchart.component';

describe('ExpensesBudgetsBarchartComponent', () => {
  let component: ExpensesBudgetsBarchartComponent;
  let fixture: ComponentFixture<ExpensesBudgetsBarchartComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ExpensesBudgetsBarchartComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ExpensesBudgetsBarchartComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
