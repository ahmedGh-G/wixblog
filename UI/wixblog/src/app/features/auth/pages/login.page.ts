import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { provideIcons } from '@ng-icons/core';
import { lucideAlertCircle, lucideLoaderCircle, lucideX } from '@ng-icons/lucide';
import { AuthFacadeService } from '@core/auth/AuthFacadeService';
import { LoginFormComponent } from '@features/auth/components/loginForm.component';

/**
 * Sign in page linked seamlessly with real backend functional services via AuthStore.
 *
 * Sits under `guestGuard` and `AuthLayout`, so a signed-in visitor is bounced before it
 * renders. On success it returns to whatever `?next=` asked for, which is what `authGuard`
 * put there.
 */
@Component({
  selector: 'app-login-page',
  imports: [LoginFormComponent],
  providers: [provideIcons({ lucideLoaderCircle, lucideAlertCircle, lucideX })],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="flex min-h-[80vh] items-center justify-center p-4">
      <div class="w-full max-w-md">
        <!-- Structural Bindings Mapping Directly onto Presentation Slits -->
        <app-login-form
          [loading]="isLoading()"
          [errorMessage]="apiError()"
          [paths]="navPaths"
          (formSubmitted)="executeLoginAttempt($event)"
          (clearError)="resetErrorState()"
        />
      </div>
    </div>
  `,
  styles: [],
})
export class LoginPage {
  // Core System Pipeline States
  isLoading = signal(false);
  apiError = signal<string | null>(null);
  // Clean Configuration Object Injection
  navPaths = {
    register: '/register',
    forgotPassword: '/forgot-password',
  };
  private facade = inject(AuthFacadeService);

  executeLoginAttempt(credentials: any): void {
    this.isLoading.set(true);
    this.apiError.set(null);

    this.facade.login({ email: credentials.email, password: credentials.password }).subscribe({
      next: () => {
        this.isLoading.set(false);
      },
      error: (err) => {
        this.isLoading.set(false);
        this.apiError.set(err.error?.message || 'Authentication error encountered.');
      },
    });
  }

  resetErrorState(): void {
    this.apiError.set(null);
  }
}
