import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddKeyContactComponent } from './add-key-contact.component';

describe('AddKeyContactComponent', () => {
  let component: AddKeyContactComponent;
  let fixture: ComponentFixture<AddKeyContactComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddKeyContactComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddKeyContactComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
