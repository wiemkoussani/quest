import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { MultipleValuesGridColumnComponent } from './multiple-values-grid-column.component';

describe('MultipleValuesGridColumnComponent', () => {
  let component: MultipleValuesGridColumnComponent;
  let fixture: ComponentFixture<MultipleValuesGridColumnComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [MultipleValuesGridColumnComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MultipleValuesGridColumnComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
