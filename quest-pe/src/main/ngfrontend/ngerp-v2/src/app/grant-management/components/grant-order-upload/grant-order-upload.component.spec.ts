import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantOrderUploadComponent } from './grant-order-upload.component';

describe('GrantOrderUploadComponent', () => {
  let component: GrantOrderUploadComponent;
  let fixture: ComponentFixture<GrantOrderUploadComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantOrderUploadComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantOrderUploadComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
