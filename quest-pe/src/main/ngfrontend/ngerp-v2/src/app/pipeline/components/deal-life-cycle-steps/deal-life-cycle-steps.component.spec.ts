import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { DealLifeCycleStepsComponent } from './deal-life-cycle-steps.component';

describe('DealLifeCycleStepsComponent', () => {
  let component: DealLifeCycleStepsComponent;
  let fixture: ComponentFixture<DealLifeCycleStepsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [DealLifeCycleStepsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DealLifeCycleStepsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
