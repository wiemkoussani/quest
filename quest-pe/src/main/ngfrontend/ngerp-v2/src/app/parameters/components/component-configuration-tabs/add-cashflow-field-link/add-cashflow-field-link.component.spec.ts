import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddCashflowFieldLinkComponent } from './add-cashflow-field-link.component';

describe('AddCashflowFieldLinkComponent', () => {
  let component: AddCashflowFieldLinkComponent;
  let fixture: ComponentFixture<AddCashflowFieldLinkComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ AddCashflowFieldLinkComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddCashflowFieldLinkComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
