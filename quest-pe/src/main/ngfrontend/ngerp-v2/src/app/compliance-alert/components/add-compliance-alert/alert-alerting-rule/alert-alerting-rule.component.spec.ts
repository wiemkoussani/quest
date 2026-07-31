import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AlertAlertingRuleComponent } from './alert-alerting-rule.component';

describe('AlertAlertingRuleComponent', () => {
  let component: AlertAlertingRuleComponent;
  let fixture: ComponentFixture<AlertAlertingRuleComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AlertAlertingRuleComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AlertAlertingRuleComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
