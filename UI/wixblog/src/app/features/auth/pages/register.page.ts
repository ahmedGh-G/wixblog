import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { lucideAlertCircle, lucideLoaderCircle, lucideX } from '@ng-icons/lucide';
import { RouterLink } from '@angular/router';
import { HlmButtonImports } from '@spartan-ng/helm/button';
import { HlmInputGroupImports } from '@spartan-ng/helm/input-group';
import { HlmLabelImports } from '@spartan-ng/helm/label';

import { PATHS } from '@shared/paths';
import { AuthFacadeService } from '@core/auth/AuthFacadeService';

@Component({
  selector: 'app-register-page',
  standalone: true,
  imports: [NgIcon, RouterLink, HlmButtonImports, HlmInputGroupImports, HlmLabelImports],
  providers: [provideIcons({ lucideLoaderCircle, lucideAlertCircle, lucideX })],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="flex min-h-[80vh] items-center justify-center p-4">
      <div class="w-full max-w-md rounded-2xl border bg-background p-6 shadow-sm">
        <h1 class="text-lg font-semibold">Create your account</h1>
        <p class="text-muted-foreground mt-1 text-sm">
          Join WixBlog and start sharing your stories.
        </p>

        <form class="mt-6 grid gap-4" (submit)="submit($event)">
          <div class="grid gap-1.5">
            <label hlmLabel for="email">Email</label>
            <input
              hlmInputGroupInput
              id="email"
              name="email"
              type="email"
              autocomplete="email"
              required
              [value]="email()"
              (input)="email.set(asValue($event))"
              [class.border-destructive]="error()"
            />
          </div>

          <div class="grid gap-1.5">
            <label hlmLabel for="username">Username</label>
            <input
              hlmInputGroupInput
              id="username"
              name="username"
              type="text"
              autocomplete="username"
              required
              minlength="3"
              maxlength="30"
              [value]="username()"
              (input)="username.set(asValue($event))"
              [class.border-destructive]="error()"
            />
          </div>

          <div class="grid gap-1.5">
            <label hlmLabel for="password">Password</label>
            <input
              hlmInputGroupInput
              id="password"
              name="password"
              type="password"
              autocomplete="new-password"
              required
              minlength="8"
              maxlength="72"
              [value]="password()"
              (input)="password.set(asValue($event))"
              [class.border-destructive]="error()"
            />
          </div>

          <div class="grid gap-1.5">
            <label hlmLabel for="confirmPassword">Confirm password</label>
            <input
              hlmInputGroupInput
              id="confirmPassword"
              name="confirmPassword"
              type="password"
              autocomplete="new-password"
              required
              [value]="confirmPassword()"
              (input)="confirmPassword.set(asValue($event))"
              [class.border-destructive]="error() || !passwordsMatch()"
            />
            @if (!passwordsMatch() && confirmPassword().length > 0) {
              <p class="text-destructive text-xs" aria-live="polite">Passwords do not match</p>
            }
          </div>

          @if (error(); as message) {
            <div
              class="flex items-center gap-2 p-3 text-sm bg-destructive/10 border border-destructive/20 rounded-lg text-destructive"
              role="alert"
            >
              <ng-icon name="lucideAlertCircle" class="size-4 shrink-0" aria-hidden="true" />
              <span class="flex-1">{{ message }}</span>
              <button
                type="button"
                class="text-destructive/70 hover:text-destructive"
                (click)="clearError()"
                aria-label="Dismiss error"
              >
                <ng-icon name="lucideX" class="size-4" aria-hidden="true" />
              </button>
            </div>
          }

          <button
            hlmBtn
            type="submit"
            class="w-full"
            [disabled]="pending() || !passwordsMatch() || !email() || !username()"
          >
            @if (pending()) {
              <ng-icon name="lucideLoaderCircle" class="animate-spin size-4" aria-hidden="true" />
              Creating account...
            } @else {
              Create account
            }
          </button>
        </form>

        <p class="text-muted-foreground mt-6 text-sm text-center">
          Already have an account?
          <a class="ml-1 hover:text-foreground hover:underline" [routerLink]="PATHS.login">
            Sign in
          </a>
        </p>
      </div>
    </div>
  `,
})
export class RegisterPage {
  protected readonly PATHS = PATHS;
  // Local component states managing form submission metrics securely
  protected readonly email = signal('');
  protected readonly username = signal('');
  protected readonly password = signal('');
  protected readonly confirmPassword = signal('');
  protected readonly pending = signal(false);
  protected readonly error = signal<string | null>(null);
  // Computed signal checking value parity reactively
  protected passwordsMatch = computed(() => {
    return this.password() === this.confirmPassword() && this.password().length >= 8;
  });
  private facade = inject(AuthFacadeService);

  protected asValue(event: Event): string {
    return (event.target as HTMLInputElement).value;
  }

  protected clearError(): void {
    this.error.set(null);
  }

  protected submit(event: Event): void {
    event.preventDefault();
    if (this.pending() || !this.passwordsMatch()) return;

    this.pending.set(true);
    this.error.set(null);

    this.facade
      .register({
        email: this.email(),
        username: this.username(),
        password: this.password(),
      })
      .subscribe({
        next: () => {
          this.pending.set(false);
        },
        error: (err: { error: { message: any } }) => {
          this.pending.set(false);
          this.error.set(
            err.error?.message || 'Registration failed. Username or email might be taken.',
          );
        },
      });
  }
}
