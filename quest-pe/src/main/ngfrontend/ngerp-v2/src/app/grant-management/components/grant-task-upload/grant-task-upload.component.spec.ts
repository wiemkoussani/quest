import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantTaskUploadComponent } from './grant-task-upload.component';

describe('GrantTaskUploadComponent', () => {
  let component: GrantTaskUploadComponent;
  let fixture: ComponentFixture<GrantTaskUploadComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantTaskUploadComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantTaskUploadComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
