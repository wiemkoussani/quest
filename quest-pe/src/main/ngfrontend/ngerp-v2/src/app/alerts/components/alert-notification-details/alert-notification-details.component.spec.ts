import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AlertNotificationDetailsComponent } from './alert-notification-details.component';

describe('AlertNotificationDetailsComponent', () => {
  let component: AlertNotificationDetailsComponent;
  let fixture: ComponentFixture<AlertNotificationDetailsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AlertNotificationDetailsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AlertNotificationDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
