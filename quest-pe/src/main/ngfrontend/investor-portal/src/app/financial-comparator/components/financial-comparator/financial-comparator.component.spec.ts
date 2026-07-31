import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { FinancialComparatorComponent } from './financial-comparator.component';

describe('FinancialComparatorComponent', () => {
  let component: FinancialComparatorComponent;
  let fixture: ComponentFixture<FinancialComparatorComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [FinancialComparatorComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FinancialComparatorComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
