import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddComplianceAlertComponent } from './add-compliance-alert.component';

describe('AddComplianceAlertComponent', () => {
  let component: AddComplianceAlertComponent;
  let fixture: ComponentFixture<AddComplianceAlertComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddComplianceAlertComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddComplianceAlertComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
