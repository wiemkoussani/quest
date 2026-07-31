import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TableBudgetsExpensesComponent } from './table-budgets-expenses.component';

describe('TableBudgetsExpensesComponent', () => {
  let component: TableBudgetsExpensesComponent;
  let fixture: ComponentFixture<TableBudgetsExpensesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [TableBudgetsExpensesComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(TableBudgetsExpensesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
