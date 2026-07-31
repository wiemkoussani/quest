import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ExpensesRepartitionChartComponent } from './expenses-repartition-chart.component';

describe('ExpensesRepartitionChartComponent', () => {
  let component: ExpensesRepartitionChartComponent;
  let fixture: ComponentFixture<ExpensesRepartitionChartComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ExpensesRepartitionChartComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ExpensesRepartitionChartComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
