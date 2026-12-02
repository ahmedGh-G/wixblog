import { ChangeDetectionStrategy, Component, input, output, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { lucideAlertCircle, lucideLoaderCircle, lucideX } from '@ng-icons/lucide';
import { HlmButtonImports } from '@spartan-ng/helm/button';
import { HlmInputGroupImports } from '@spartan-ng/helm/input-group';
import { HlmLabelImports } from '@spartan-ng/helm/label';

@Component({
  selector: 'app-login-form',
  standalone: true,
  imports: [NgIcon, RouterLink, HlmButtonImports, HlmInputGroupImports, HlmLabelImports],
  providers: [provideIcons({ lucideLoaderCircle, lucideAlertCircle, lucideX })],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="rounded-2xl border bg-background p-6 shadow-sm">
      <h1 class="text-lg font-semibold">Welcome back</h1>
      <p class="text-muted-foreground mt-1 text-sm">Sign in to continue to WixBlog.</p>

      <form class="mt-6 grid gap-4" (submit)="onSubmit($event)">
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
            [class.border-destructive]="errorMessage()"
          />
        </div>

        <div class="grid gap-1.5">
          <label hlmLabel for="password">Password</label>
          <input
            hlmInputGroupInput
            id="password"
            name="password"
            type="password"
            autocomplete="current-password"
            required
            [value]="password()"
            (input)="password.set(asValue($event))"
            [class.border-destructive]="errorMessage()"
          />
        </div>

        @if (errorMessage(); as message) {
          <div
            class="flex items-center gap-2 p-3 text-sm bg-destructive/10 border border-destructive/20 rounded-lg text-destructive"
            role="alert"
          >
            <ng-icon name="lucideAlertCircle" class="size-4 shrink-0" aria-hidden="true" />
            <span class="flex-1">{{ message }}</span>
            <button
              type="button"
              class="text-destructive/70 hover:text-destructive"
              aria-label="Dismiss error"
              (click)="clearError.emit()"
            >
              <ng-icon name="lucideX" class="size-4" aria-hidden="true" />
            </button>
          </div>
        }

        <button
          hlmBtn
          type="submit"
          class="w-full"
          [disabled]="loading() || !email() || !password()"
        >
          @if (loading()) {
            <ng-icon name="lucideLoaderCircle" class="animate-spin size-4" aria-hidden="true" />
            Signing in...
          } @else {
            Sign in
          }
        </button>
      </form>

      <p class="text-muted-foreground mt-6 text-sm">
        <a class="hover:text-foreground hover:underline" [routerLink]="paths().forgotPassword">
          Forgot your password?
        </a>
      </p>

      <p class="text-muted-foreground mt-4 text-sm text-center">
        Don't have an account?
        <a class="ml-1 hover:text-foreground hover:underline" [routerLink]="paths().register">
          Create one
        </a>
      </p>
    </div>
  `,
})
export class LoginFormComponent {
  // Pure Input Properties
  loading = input<boolean>(false);
  errorMessage = input<string | null>(null);
  paths = input<{ register: string; forgotPassword: string }>({
    register: '/register',
    forgotPassword: '/forgot-password',
  });

  // Event Output Streams
  formSubmitted = output<{ email: string; password: string }>();
  clearError = output<void>();

  // Local Reactive Form UI States
  email = signal('');
  password = signal('');

  asValue(event: Event): string {
    return (event.target as HTMLInputElement).value;
  }

  onSubmit(event: Event): void {
    event.preventDefault();
    if (this.email() && this.password()) {
      this.formSubmitted.emit({
        email: this.email(),
        password: this.password(),
      });
    }
  }
}
