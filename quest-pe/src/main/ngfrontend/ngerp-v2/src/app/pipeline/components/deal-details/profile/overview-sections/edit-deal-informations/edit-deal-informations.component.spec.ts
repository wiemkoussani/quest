import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EditDealInformationsComponent } from './edit-deal-informations.component';

describe('EditDealInformationsComponent', () => {
  let component: EditDealInformationsComponent;
  let fixture: ComponentFixture<EditDealInformationsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [EditDealInformationsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(EditDealInformationsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
