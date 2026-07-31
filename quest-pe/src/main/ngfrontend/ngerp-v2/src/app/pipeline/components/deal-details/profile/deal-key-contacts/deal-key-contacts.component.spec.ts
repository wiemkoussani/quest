import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DealKeyContactsComponent } from './deal-key-contacts.component';

describe('DealKeyContactsComponent', () => {
  let component: DealKeyContactsComponent;
  let fixture: ComponentFixture<DealKeyContactsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DealKeyContactsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DealKeyContactsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
