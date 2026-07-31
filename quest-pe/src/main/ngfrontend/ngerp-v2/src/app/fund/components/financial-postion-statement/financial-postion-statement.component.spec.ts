import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { FinancialPostionStatementComponent } from './financial-postion-statement.component';

describe('FinancialPostionStatementComponent', () => {
  let component: FinancialPostionStatementComponent;
  let fixture: ComponentFixture<FinancialPostionStatementComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [FinancialPostionStatementComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FinancialPostionStatementComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
