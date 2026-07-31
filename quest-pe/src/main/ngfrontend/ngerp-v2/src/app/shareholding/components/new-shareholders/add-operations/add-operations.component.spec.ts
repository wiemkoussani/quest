import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddOperationsComponent } from './add-operations.component';

describe('AddOperationsComponent', () => {
  let component: AddOperationsComponent;
  let fixture: ComponentFixture<AddOperationsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddOperationsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddOperationsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
