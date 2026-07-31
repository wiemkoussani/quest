import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { SelectionEditWindowComponent } from './selection-edit-window.component';

describe('SelectionEditWindowComponent', () => {
  let component: SelectionEditWindowComponent;
  let fixture: ComponentFixture<SelectionEditWindowComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [SelectionEditWindowComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SelectionEditWindowComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
