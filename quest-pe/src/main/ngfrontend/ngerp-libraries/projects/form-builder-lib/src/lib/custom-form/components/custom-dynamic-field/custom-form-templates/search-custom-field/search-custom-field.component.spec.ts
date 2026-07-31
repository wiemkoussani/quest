import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SearchCustomFieldComponent } from './search-custom-field.component';

describe('SearchCustomFieldComponent', () => {
  let component: SearchCustomFieldComponent;
  let fixture: ComponentFixture<SearchCustomFieldComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [SearchCustomFieldComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(SearchCustomFieldComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
