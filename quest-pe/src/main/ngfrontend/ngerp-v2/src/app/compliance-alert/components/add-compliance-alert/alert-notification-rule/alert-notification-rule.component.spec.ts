import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AlertNotificationRuleComponent } from './alert-notification-rule.component';

describe('AlertNotificationRuleComponent', () => {
  let component: AlertNotificationRuleComponent;
  let fixture: ComponentFixture<AlertNotificationRuleComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AlertNotificationRuleComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AlertNotificationRuleComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
