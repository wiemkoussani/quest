import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RuleOperandValuesComponent } from './rule-operand-values.component';

describe('RuleOperandValuesComponent', () => {
  let component: RuleOperandValuesComponent;
  let fixture: ComponentFixture<RuleOperandValuesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [RuleOperandValuesComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(RuleOperandValuesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
