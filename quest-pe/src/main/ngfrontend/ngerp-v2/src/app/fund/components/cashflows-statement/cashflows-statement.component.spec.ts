import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { CashflowsStatementComponent } from './cashflows-statement.component';

describe('CashflowsStatementComponent', () => {
  let component: CashflowsStatementComponent;
  let fixture: ComponentFixture<CashflowsStatementComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [CashflowsStatementComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CashflowsStatementComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
