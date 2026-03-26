import { TestBed } from '@angular/core/testing';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({});
    service = TestBed.inject(AuthService);
  });

  afterEach(() => {
    localStorage.clear();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should not be logged in initially', () => {
    expect(service.isLoggedIn).toBeFalse();
    expect(service.currentUserValue).toBeNull();
  });

  it('should login with valid admin credentials', (done) => {
    service.login({ username: 'admin', password: 'admin123' }).subscribe(user => {
      expect(user).toBeTruthy();
      expect(user!.username).toBe('admin');
      expect(user!.role).toBe('admin');
      expect(service.isLoggedIn).toBeTrue();
      expect(service.isAdmin).toBeTrue();
      done();
    });
  });

  it('should login with valid user credentials', (done) => {
    service.login({ username: 'user', password: 'user123' }).subscribe(user => {
      expect(user).toBeTruthy();
      expect(user!.username).toBe('user');
      expect(user!.role).toBe('user');
      expect(service.isLoggedIn).toBeTrue();
      expect(service.isAdmin).toBeFalse();
      done();
    });
  });

  it('should return null for invalid credentials', (done) => {
    service.login({ username: 'wrong', password: 'wrong' }).subscribe(user => {
      expect(user).toBeNull();
      expect(service.isLoggedIn).toBeFalse();
      done();
    });
  });

  it('should store user in localStorage on login', (done) => {
    service.login({ username: 'admin', password: 'admin123' }).subscribe(() => {
      const stored = localStorage.getItem('currentUser');
      expect(stored).toBeTruthy();
      const parsed = JSON.parse(stored!);
      expect(parsed.username).toBe('admin');
      done();
    });
  });

  it('should logout and clear state', (done) => {
    service.login({ username: 'admin', password: 'admin123' }).subscribe(() => {
      service.logout();
      expect(service.isLoggedIn).toBeFalse();
      expect(service.currentUserValue).toBeNull();
      expect(localStorage.getItem('currentUser')).toBeNull();
      done();
    });
  });

  it('should register a new user', (done) => {
    service.registerUser({
      username: 'newuser',
      password: 'pass123',
      fullName: 'New User',
      email: 'new@test.com',
      role: 'user'
    }).subscribe(user => {
      expect(user).toBeTruthy();
      expect(user.username).toBe('newuser');
      expect(user.id).toBeGreaterThan(0);
      done();
    });
  });

  it('should get users with masked passwords', (done) => {
    service.getUsers().subscribe(users => {
      expect(users.length).toBeGreaterThanOrEqual(2);
      users.forEach(u => {
        expect(u.password).toBe('***');
      });
      done();
    });
  });

  it('should emit current user via observable', (done) => {
    service.login({ username: 'admin', password: 'admin123' }).subscribe(() => {
      service.currentUser$.subscribe(user => {
        if (user) {
          expect(user.username).toBe('admin');
          done();
        }
      });
    });
  });
});
