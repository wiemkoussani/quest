import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { PeriodIdentifierInputComponent } from './period-identifier-input.component';

describe('PeriodIdentifierInputComponent', () => {
  let component: PeriodIdentifierInputComponent;
  let fixture: ComponentFixture<PeriodIdentifierInputComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [PeriodIdentifierInputComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PeriodIdentifierInputComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
