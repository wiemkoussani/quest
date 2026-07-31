import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ContactGrantsDetailsComponent } from './contact-grants-details.component';

describe('ContactGrantsDetailsComponent', () => {
  let component: ContactGrantsDetailsComponent;
  let fixture: ComponentFixture<ContactGrantsDetailsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ContactGrantsDetailsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ContactGrantsDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
