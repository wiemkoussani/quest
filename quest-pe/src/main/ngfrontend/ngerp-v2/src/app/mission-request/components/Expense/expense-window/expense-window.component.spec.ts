import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ExpenseWindowComponent } from './expense-window.component';

describe('ExpenseWindowComponent', () => {
  let component: ExpenseWindowComponent;
  let fixture: ComponentFixture<ExpenseWindowComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ExpenseWindowComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ExpenseWindowComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
