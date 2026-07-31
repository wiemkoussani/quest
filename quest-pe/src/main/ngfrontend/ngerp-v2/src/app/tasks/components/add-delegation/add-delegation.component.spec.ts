import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddDelegationComponent } from './add-delegation.component';

describe('AddDelegationComponent', () => {
  let component: AddDelegationComponent;
  let fixture: ComponentFixture<AddDelegationComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddDelegationComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddDelegationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
