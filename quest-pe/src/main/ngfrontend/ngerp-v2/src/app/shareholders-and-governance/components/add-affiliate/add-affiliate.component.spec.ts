import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddAffiliateComponent } from './add-affiliate.component';

describe('AddAffiliateComponent', () => {
  let component: AddAffiliateComponent;
  let fixture: ComponentFixture<AddAffiliateComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddAffiliateComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddAffiliateComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
