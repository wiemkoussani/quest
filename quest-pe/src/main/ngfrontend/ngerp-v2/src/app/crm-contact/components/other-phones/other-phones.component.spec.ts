import { ComponentFixture, TestBed } from '@angular/core/testing';

import { OtherPhonesComponent } from './other-phones.component';

describe('OtherPhonesComponent', () => {
  let component: OtherPhonesComponent;
  let fixture: ComponentFixture<OtherPhonesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [OtherPhonesComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(OtherPhonesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
