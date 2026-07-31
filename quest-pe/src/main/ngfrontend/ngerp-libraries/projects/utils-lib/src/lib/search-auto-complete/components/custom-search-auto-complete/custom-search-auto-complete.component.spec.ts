import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CustomSearchAutoCompleteComponent } from './custom-search-auto-complete.component';

describe('CustomSearchAutoCompleteComponent', () => {
  let component: CustomSearchAutoCompleteComponent;
  let fixture: ComponentFixture<CustomSearchAutoCompleteComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [CustomSearchAutoCompleteComponent]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(CustomSearchAutoCompleteComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
