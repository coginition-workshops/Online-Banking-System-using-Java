import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { authGuard, adminGuard } from './auth.guard';
import { AuthService } from '../services/auth.service';
import { ActivatedRouteSnapshot, RouterStateSnapshot } from '@angular/router';

describe('Auth Guards', () => {
  let authService: AuthService;
  let router: Router;
  let mockRoute: ActivatedRouteSnapshot;
  let mockState: RouterStateSnapshot;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        {
          provide: Router,
          useValue: { navigate: jasmine.createSpy('navigate') }
        }
      ]
    });
    authService = TestBed.inject(AuthService);
    router = TestBed.inject(Router);
    mockRoute = {} as ActivatedRouteSnapshot;
    mockState = {} as RouterStateSnapshot;
  });

  afterEach(() => {
    localStorage.clear();
  });

  describe('authGuard', () => {
    it('should return false and redirect to login when not logged in', () => {
      const result = TestBed.runInInjectionContext(() =>
        authGuard(mockRoute, mockState)
      );
      expect(result).toBeFalse();
      expect(router.navigate).toHaveBeenCalledWith(['/login']);
    });

    it('should return true when logged in', (done) => {
      authService.login({ username: 'user', password: 'user123' }).subscribe(() => {
        const result = TestBed.runInInjectionContext(() =>
          authGuard(mockRoute, mockState)
        );
        expect(result).toBeTrue();
        done();
      });
    });
  });

  describe('adminGuard', () => {
    it('should return false and redirect to dashboard when not logged in', () => {
      const result = TestBed.runInInjectionContext(() =>
        adminGuard(mockRoute, mockState)
      );
      expect(result).toBeFalse();
      expect(router.navigate).toHaveBeenCalledWith(['/dashboard']);
    });

    it('should return false and redirect to dashboard for non-admin user', (done) => {
      authService.login({ username: 'user', password: 'user123' }).subscribe(() => {
        const result = TestBed.runInInjectionContext(() =>
          adminGuard(mockRoute, mockState)
        );
        expect(result).toBeFalse();
        expect(router.navigate).toHaveBeenCalledWith(['/dashboard']);
        done();
      });
    });

    it('should return true for admin user', (done) => {
      authService.login({ username: 'admin', password: 'admin123' }).subscribe(() => {
        const result = TestBed.runInInjectionContext(() =>
          adminGuard(mockRoute, mockState)
        );
        expect(result).toBeTrue();
        done();
      });
    });
  });
});
