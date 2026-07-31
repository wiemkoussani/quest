import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddShareholders2Component } from './add-shareholders2.component';

describe('AddShareholders2Component', () => {
  let component: AddShareholders2Component;
  let fixture: ComponentFixture<AddShareholders2Component>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddShareholders2Component],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddShareholders2Component);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
