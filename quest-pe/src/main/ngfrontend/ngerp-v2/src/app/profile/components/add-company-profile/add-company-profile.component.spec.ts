import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddCompanyProfileComponent } from './add-company-profile.component';

describe('AddCompanyProfileComponent', () => {
  let component: AddCompanyProfileComponent;
  let fixture: ComponentFixture<AddCompanyProfileComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddCompanyProfileComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddCompanyProfileComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
