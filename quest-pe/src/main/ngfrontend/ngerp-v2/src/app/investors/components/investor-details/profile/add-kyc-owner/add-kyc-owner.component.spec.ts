import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddKycOwnerComponent } from './add-kyc-owner.component';

describe('AddKycOwnerComponent', () => {
  let component: AddKycOwnerComponent;
  let fixture: ComponentFixture<AddKycOwnerComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ AddKycOwnerComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddKycOwnerComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
