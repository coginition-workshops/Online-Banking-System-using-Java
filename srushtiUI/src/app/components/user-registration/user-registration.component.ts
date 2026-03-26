import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { User } from '../../models/user.model';

@Component({
  selector: 'app-user-registration',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './user-registration.component.html',
  styleUrl: './user-registration.component.scss'
})
export class UserRegistrationComponent implements OnInit {
  users: User[] = [];
  showForm = false;
  successMessage = '';
  errorMessage = '';

  newUser = {
    username: '',
    password: '',
    fullName: '',
    email: '',
    role: 'user' as 'admin' | 'user'
  };

  constructor(private authService: AuthService) {}

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers(): void {
    this.authService.getUsers().subscribe(users => {
      this.users = users;
    });
  }

  toggleForm(): void {
    this.showForm = !this.showForm;
    this.resetForm();
  }

  onRegister(): void {
    if (!this.newUser.username || !this.newUser.password || !this.newUser.fullName || !this.newUser.email) {
      this.errorMessage = 'All fields are required';
      return;
    }

    this.authService.registerUser(this.newUser).subscribe({
      next: () => {
        this.successMessage = 'User registered successfully!';
        this.errorMessage = '';
        this.resetForm();
        this.loadUsers();
        setTimeout(() => this.successMessage = '', 3000);
      },
      error: () => {
        this.errorMessage = 'Registration failed. Please try again.';
      }
    });
  }

  private resetForm(): void {
    this.newUser = {
      username: '',
      password: '',
      fullName: '',
      email: '',
      role: 'user'
    };
    this.errorMessage = '';
  }
}
