import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EditDealProfileComponent } from './edit-deal-profile.component';

describe('EditDealProfileComponent', () => {
  let component: EditDealProfileComponent;
  let fixture: ComponentFixture<EditDealProfileComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [EditDealProfileComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(EditDealProfileComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
