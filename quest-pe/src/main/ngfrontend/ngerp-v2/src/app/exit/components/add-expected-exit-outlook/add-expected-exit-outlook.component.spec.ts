import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddExpectedExitOutlookComponent } from './add-expected-exit-outlook.component';

describe('AddExpectedExitOutlookComponent', () => {
  let component: AddExpectedExitOutlookComponent;
  let fixture: ComponentFixture<AddExpectedExitOutlookComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddExpectedExitOutlookComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddExpectedExitOutlookComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
