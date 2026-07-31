import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ContactRotateCardComponent } from './contact-rotate-card.component';

describe('ContactRotateCardComponent', () => {
  let component: ContactRotateCardComponent;
  let fixture: ComponentFixture<ContactRotateCardComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ContactRotateCardComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ContactRotateCardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
