import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ContactMailingListComponent } from './contact-mailing-list.component';

describe('ContactMailingListComponent', () => {
  let component: ContactMailingListComponent;
  let fixture: ComponentFixture<ContactMailingListComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ContactMailingListComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ContactMailingListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
