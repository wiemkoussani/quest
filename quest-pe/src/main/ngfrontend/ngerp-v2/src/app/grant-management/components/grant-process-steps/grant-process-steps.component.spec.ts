import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantProcessStepsComponent } from './grant-process-steps.component';

describe('GrantProcessStepsComponent', () => {
  let component: GrantProcessStepsComponent;
  let fixture: ComponentFixture<GrantProcessStepsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantProcessStepsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantProcessStepsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
