import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { EditWrapperComponent } from './edit-wrapper.component';

describe('EditWrapperComponent', () => {
  let component: EditWrapperComponent;
  let fixture: ComponentFixture<EditWrapperComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [EditWrapperComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EditWrapperComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
