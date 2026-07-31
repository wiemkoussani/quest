import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { MondatoryFieldsComponent } from './mondatory-fields.component';

describe('MondatoryFieldsComponent', () => {
  let component: MondatoryFieldsComponent;
  let fixture: ComponentFixture<MondatoryFieldsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [MondatoryFieldsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MondatoryFieldsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
