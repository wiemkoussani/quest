import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { GovernanceMeetingsComponent } from './governance-meetings.component';

describe('GovernanceMeetingsComponent', () => {
  let component: GovernanceMeetingsComponent;
  let fixture: ComponentFixture<GovernanceMeetingsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [GovernanceMeetingsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(GovernanceMeetingsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
