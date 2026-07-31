import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { LifeCycleStepComponent } from './life-cycle-step.component';

describe('LifeCycleStepComponent', () => {
  let component: LifeCycleStepComponent;
  let fixture: ComponentFixture<LifeCycleStepComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LifeCycleStepComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LifeCycleStepComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
