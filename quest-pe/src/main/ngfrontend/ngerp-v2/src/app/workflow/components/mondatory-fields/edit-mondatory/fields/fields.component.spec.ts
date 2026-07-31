import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { Fields } from './fields.component';

describe('Fields', () => {
  let component: Fields;
  let fixture: ComponentFixture<Fields>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [Fields],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(Fields);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
