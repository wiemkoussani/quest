import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddGovernanceComponent } from './add-governance.component';

describe('AddGovernanceComponent', () => {
  let component: AddGovernanceComponent;
  let fixture: ComponentFixture<AddGovernanceComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddGovernanceComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddGovernanceComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
