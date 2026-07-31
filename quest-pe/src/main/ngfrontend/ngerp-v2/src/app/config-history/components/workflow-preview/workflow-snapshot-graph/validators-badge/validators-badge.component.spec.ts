import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ValidatorsBadgeComponent } from './validators-badge.component';

describe('ValidatorsBadgeComponent', () => {
  let component: ValidatorsBadgeComponent;
  let fixture: ComponentFixture<ValidatorsBadgeComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ValidatorsBadgeComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ValidatorsBadgeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
