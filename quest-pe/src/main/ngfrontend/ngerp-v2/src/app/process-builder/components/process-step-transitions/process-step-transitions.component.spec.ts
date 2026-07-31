import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ProcessStepTransitionsComponent } from './process-step-transitions.component';

describe('ProcessStepTransitionsComponent', () => {
  let component: ProcessStepTransitionsComponent;
  let fixture: ComponentFixture<ProcessStepTransitionsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ProcessStepTransitionsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ProcessStepTransitionsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
