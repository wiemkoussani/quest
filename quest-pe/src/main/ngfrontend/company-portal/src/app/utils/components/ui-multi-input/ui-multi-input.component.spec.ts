import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { UiMultiInputComponent } from './ui-multi-input.component';

describe('UiMultiInputComponent', () => {
  let component: UiMultiInputComponent;
  let fixture: ComponentFixture<UiMultiInputComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [UiMultiInputComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(UiMultiInputComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
