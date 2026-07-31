import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ComprehensiveIncomeStatementComponent } from './comprehensive-income-statement.component';

describe('ComprehensiveIncomeStatementComponent', () => {
  let component: ComprehensiveIncomeStatementComponent;
  let fixture: ComponentFixture<ComprehensiveIncomeStatementComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ComprehensiveIncomeStatementComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ComprehensiveIncomeStatementComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
