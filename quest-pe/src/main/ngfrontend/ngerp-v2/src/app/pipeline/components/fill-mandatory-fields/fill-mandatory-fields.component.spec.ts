import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { FillMandatoryFieldsComponent } from './fill-mandatory-fields.component';

describe('FillMandatoryFieldsComponent', () => {
  let component: FillMandatoryFieldsComponent;
  let fixture: ComponentFixture<FillMandatoryFieldsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [FillMandatoryFieldsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FillMandatoryFieldsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
