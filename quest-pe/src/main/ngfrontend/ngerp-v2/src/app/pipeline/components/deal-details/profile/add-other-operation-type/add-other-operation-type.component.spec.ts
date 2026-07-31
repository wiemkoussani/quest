import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddOtherOperationTypeComponent } from './add-other-operation-type.component';

describe('AddOtherOperationTypeComponent', () => {
  let component: AddOtherOperationTypeComponent;
  let fixture: ComponentFixture<AddOtherOperationTypeComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddOtherOperationTypeComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddOtherOperationTypeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
