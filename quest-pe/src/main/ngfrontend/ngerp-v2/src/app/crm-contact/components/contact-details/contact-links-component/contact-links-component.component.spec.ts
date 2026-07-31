import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ContactLinksComponentComponent } from './contact-links-component.component';

describe('ContactLinksComponentComponent', () => {
  let component: ContactLinksComponentComponent;
  let fixture: ComponentFixture<ContactLinksComponentComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ContactLinksComponentComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ContactLinksComponentComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
