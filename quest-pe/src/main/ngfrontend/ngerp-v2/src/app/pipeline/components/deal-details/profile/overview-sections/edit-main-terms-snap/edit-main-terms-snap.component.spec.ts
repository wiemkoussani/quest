import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EditMainTermsSnapComponent } from './edit-main-terms-snap.component';

describe('EditMainTermsSnapComponent', () => {
  let component: EditMainTermsSnapComponent;
  let fixture: ComponentFixture<EditMainTermsSnapComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [EditMainTermsSnapComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(EditMainTermsSnapComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
