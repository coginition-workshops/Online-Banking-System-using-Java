import { ComponentFixture, TestBed } from '@angular/core/testing';
import { LoginComponent } from './login.component';
import { AuthService } from '../../services/auth.service';
import { Router } from '@angular/router';
import { of } from 'rxjs';
import { FormsModule } from '@angular/forms';

describe('LoginComponent', () => {
  let component: LoginComponent;
  let fixture: ComponentFixture<LoginComponent>;
  let authServiceSpy: jasmine.SpyObj<AuthService>;
  let routerSpy: jasmine.SpyObj<Router>;

  beforeEach(async () => {
    authServiceSpy = jasmine.createSpyObj('AuthService', ['login'], { isLoggedIn: false });
    routerSpy = jasmine.createSpyObj('Router', ['navigate']);

    await TestBed.configureTestingModule({
      imports: [LoginComponent, FormsModule],
      providers: [
        { provide: AuthService, useValue: authServiceSpy },
        { provide: Router, useValue: routerSpy }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(LoginComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize with empty fields', () => {
    expect(component.username).toBe('');
    expect(component.password).toBe('');
    expect(component.errorMessage).toBe('');
    expect(component.isLoading).toBeFalse();
  });

  it('should show error when fields are empty', () => {
    component.onLogin();
    expect(component.errorMessage).toBe('Please enter username and password');
    expect(authServiceSpy.login).not.toHaveBeenCalled();
  });

  it('should call authService.login with credentials', () => {
    authServiceSpy.login.and.returnValue(of({ id: 1, username: 'admin', password: '', fullName: 'Admin', email: 'a@b.com', role: 'admin' as const }));
    component.username = 'admin';
    component.password = 'admin123';
    component.onLogin();
    expect(authServiceSpy.login).toHaveBeenCalledWith({ username: 'admin', password: 'admin123' });
  });

  it('should navigate to dashboard on successful login', () => {
    authServiceSpy.login.and.returnValue(of({ id: 1, username: 'admin', password: '', fullName: 'Admin', email: 'a@b.com', role: 'admin' as const }));
    component.username = 'admin';
    component.password = 'admin123';
    component.onLogin();
    expect(routerSpy.navigate).toHaveBeenCalledWith(['/dashboard']);
  });

  it('should show error on failed login', () => {
    authServiceSpy.login.and.returnValue(of(null));
    component.username = 'wrong';
    component.password = 'wrong';
    component.onLogin();
    expect(component.errorMessage).toBe('Invalid username or password');
  });

  it('should redirect to dashboard if already logged in', () => {
    const authServiceLoggedIn = jasmine.createSpyObj('AuthService', ['login'], { isLoggedIn: true });
    const routerNew = jasmine.createSpyObj('Router', ['navigate']);

    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      imports: [LoginComponent, FormsModule],
      providers: [
        { provide: AuthService, useValue: authServiceLoggedIn },
        { provide: Router, useValue: routerNew }
      ]
    });

    const newFixture = TestBed.createComponent(LoginComponent);
    newFixture.detectChanges();
    expect(routerNew.navigate).toHaveBeenCalledWith(['/dashboard']);
  });
});
