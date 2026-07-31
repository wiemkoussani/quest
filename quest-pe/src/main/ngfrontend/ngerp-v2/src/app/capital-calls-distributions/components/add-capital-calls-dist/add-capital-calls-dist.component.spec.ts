import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddCapitalCallsDistComponent } from './add-capital-calls-dist.component';

describe('AddCapitalCallsDistComponent', () => {
  let component: AddCapitalCallsDistComponent;
  let fixture: ComponentFixture<AddCapitalCallsDistComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddCapitalCallsDistComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddCapitalCallsDistComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
