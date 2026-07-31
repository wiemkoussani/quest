import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ProcessStepDetailsComponent } from './process-step-details.component';

describe('ProcessStepDetailsComponent', () => {
  let component: ProcessStepDetailsComponent;
  let fixture: ComponentFixture<ProcessStepDetailsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ProcessStepDetailsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProcessStepDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
