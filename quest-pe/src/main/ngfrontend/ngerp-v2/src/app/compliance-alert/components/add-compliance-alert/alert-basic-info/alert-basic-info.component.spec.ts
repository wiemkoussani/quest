import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AlertBasicInfoComponent } from './alert-basic-info.component';

describe('AlertBasicInfoComponent', () => {
  let component: AlertBasicInfoComponent;
  let fixture: ComponentFixture<AlertBasicInfoComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AlertBasicInfoComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AlertBasicInfoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
