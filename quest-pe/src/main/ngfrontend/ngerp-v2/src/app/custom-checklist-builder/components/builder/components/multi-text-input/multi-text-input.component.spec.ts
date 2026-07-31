import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { MultiTextInputComponent } from './multi-text-input.component';

describe('MultiTextInputComponent', () => {
  let component: MultiTextInputComponent;
  let fixture: ComponentFixture<MultiTextInputComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [MultiTextInputComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MultiTextInputComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
