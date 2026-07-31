import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { MandatoryFieldsBadgeComponent } from './mandatory-fields-badge.component';

describe('MandatoryFieldsBadgeComponent', () => {
  let component: MandatoryFieldsBadgeComponent;
  let fixture: ComponentFixture<MandatoryFieldsBadgeComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [MandatoryFieldsBadgeComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MandatoryFieldsBadgeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
