import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EditCashInCashOutComponent } from './edit-cash-in-cash-out.component';

describe('EditCashInCashOutComponent', () => {
  let component: EditCashInCashOutComponent;
  let fixture: ComponentFixture<EditCashInCashOutComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [EditCashInCashOutComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(EditCashInCashOutComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
