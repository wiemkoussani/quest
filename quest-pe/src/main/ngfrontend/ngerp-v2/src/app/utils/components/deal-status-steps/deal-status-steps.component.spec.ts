import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { DealStatusStepsComponent } from './deal-status-steps.component';

describe('DealStatusStepsComponent', () => {
  let component: DealStatusStepsComponent;
  let fixture: ComponentFixture<DealStatusStepsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [DealStatusStepsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DealStatusStepsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
