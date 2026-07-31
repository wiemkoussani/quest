import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { FinancialStatementSectionListComponent } from './financial-statement-section-list.component';

describe('FinancialStatementSectionListComponent', () => {
  let component: FinancialStatementSectionListComponent;
  let fixture: ComponentFixture<FinancialStatementSectionListComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [FinancialStatementSectionListComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FinancialStatementSectionListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
