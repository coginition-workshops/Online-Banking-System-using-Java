import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, of } from 'rxjs';
import { User, LoginRequest } from '../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private currentUserSubject: BehaviorSubject<User | null>;
  public currentUser$: Observable<User | null>;

  private users: User[] = [
    {
      id: 1,
      username: 'admin',
      password: 'admin123',
      fullName: 'System Administrator',
      email: 'admin@srushti.com',
      role: 'admin'
    },
    {
      id: 2,
      username: 'user',
      password: 'user123',
      fullName: 'Normal User',
      email: 'user@srushti.com',
      role: 'user'
    }
  ];

  constructor() {
    const storedUser = localStorage.getItem('currentUser');
    this.currentUserSubject = new BehaviorSubject<User | null>(
      storedUser ? JSON.parse(storedUser) : null
    );
    this.currentUser$ = this.currentUserSubject.asObservable();
  }

  get currentUserValue(): User | null {
    return this.currentUserSubject.value;
  }

  get isLoggedIn(): boolean {
    return !!this.currentUserSubject.value;
  }

  get isAdmin(): boolean {
    return this.currentUserSubject.value?.role === 'admin';
  }

  login(request: LoginRequest): Observable<User | null> {
    const user = this.users.find(
      u => u.username === request.username && u.password === request.password
    );
    if (user) {
      const userCopy = { ...user };
      localStorage.setItem('currentUser', JSON.stringify(userCopy));
      this.currentUserSubject.next(userCopy);
      return of(userCopy);
    }
    return of(null);
  }

  logout(): void {
    localStorage.removeItem('currentUser');
    this.currentUserSubject.next(null);
  }

  registerUser(user: Omit<User, 'id'>): Observable<User> {
    const newUser: User = {
      ...user,
      id: this.users.length + 1
    };
    this.users.push(newUser);
    return of(newUser);
  }

  getUsers(): Observable<User[]> {
    return of(this.users.map(u => ({ ...u, password: '***' })));
  }
}
