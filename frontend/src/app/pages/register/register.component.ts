import { Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { switchMap } from 'rxjs';
import { AuthService } from '../../services/auth.service';
import { errorMessage } from '../../services/error-message';

@Component({
  selector: 'app-register',
  imports: [FormsModule, RouterLink],
  templateUrl: './register.component.html',
})
export class RegisterComponent {
  username = '';
  password = '';
  error = signal<string | null>(null);

  constructor(private auth: AuthService, private router: Router) {}

  /** Create the account, then log in directly with the same credentials. */
  onSubmit(): void {
    this.error.set(null);
    this.auth.register(this.username, this.password)
      .pipe(switchMap(() => this.auth.login(this.username, this.password)))
      .subscribe({
        next: () => this.router.navigate(['/']),
        error: err => this.error.set(errorMessage(err)),
      });
  }
}
