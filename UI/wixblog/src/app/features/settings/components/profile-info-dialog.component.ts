import { ChangeDetectionStrategy, Component, computed, input, OnInit, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgIcon, provideIcons } from '@ng-icons/core';
import { lucideImage, lucideMinus, lucidePlus } from '@ng-icons/lucide';
import { HlmButtonImports } from '@shared/ui/button/src';
import { HlmDialogImports } from '@shared/ui/dialog/src';

import { BIO_MAX, NAME_MAX, PRONOUNS_MAX, type SettingsState } from '../data/settings.model';

/** What the dialog hands back; the page merges it into the store. */
export interface ProfileInfoResult {
  readonly displayName: string;
  readonly pronouns: string;
  readonly shortBio: string;
  readonly avatarUrl: string;
}

/**
 * `prototyping/settings/profile-informations-dialog.png`
 *
 * Dumb: character counters and validation live here, persistence does not.
 */
@Component({
  selector: 'app-profile-info-dialog',
  imports: [
    FormsModule,
    NgIcon,
    HlmDialogImports,
    HlmButtonImports,
  ],
  providers: [provideIcons({ lucideImage, lucidePlus, lucideMinus })],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <div class="sm:max-w-lg">
      <div hlmDialogHeader>
        <h2 hlmDialogTitle>Profile information</h2>
      </div>

      <div class="flex items-start gap-4">
        @if (avatar(); as url) {
          <img [src]="url" alt="" class="size-16 rounded-full object-cover" />
        } @else {
          <div class="bg-muted grid size-16 place-items-center rounded-full">
            <ng-icon name="lucideImage" class="text-muted-foreground size-5" />
          </div>
        }

        <div class="flex-1">
          <div class="flex gap-3">
            <button hlmBtn variant="outline" size="sm" type="button" (click)="pickPhoto()">
              Update
            </button>
            <button
              hlmBtn
              variant="ghost"
              size="sm"
              type="button"
              (click)="avatar.set(null)"
              [disabled]="!avatar()"
            >
              Remove
            </button>
          </div>
          <p class="text-muted-foreground mt-2 text-xs">
            Recommended: Square JPG, PNG, or GIF, at least 1,000 pixels per side.
          </p>
        </div>
      </div>

      <label class="text-sm">
        <span>Name*</span>
        <input
          type="text"
          [ngModel]="name()"
          (ngModelChange)="onName($event)"
          class="bg-muted/50 border-input mt-1.5 h-11 w-full rounded-sm border px-4 text-sm"
        />
        <span class="text-muted-foreground mt-1 block text-right text-xs">
          {{ name().length }}/{{ nameMax }}
        </span>
      </label>

      <label class="text-sm">
        <span>Pronouns</span>
        <input
          type="text"
          placeholder="Add..."
          [ngModel]="pronouns()"
          (ngModelChange)="onPronouns($event)"
          class="bg-muted/50 border-input mt-1.5 h-11 w-full rounded-sm border px-4 text-sm"
        />
        <span class="text-muted-foreground mt-1 block text-right text-xs">
          {{ pronouns().length }}/{{ pronounsMax }}
        </span>
      </label>

      <label class="text-sm">
        <span>Short bio</span>
        <textarea
          rows="3"
          [ngModel]="bio()"
          (ngModelChange)="bio.set($event)"
          class="bg-muted/50 border-input mt-1.5 w-full rounded-sm border p-4 text-sm"
        ></textarea>
        <span class="text-muted-foreground mt-1 block text-right text-xs">
          {{ bio().length }}/{{ bioMax }}
        </span>
      </label>

      <div hlmDialogFooter>
        <button hlmBtn variant="outline" type="button" hlmDialogClose>Cancel</button>
        <button
          hlmBtn
          type="button"
          hlmDialogClose
          [disabled]="!isDirty() || !name().trim()"
          (click)="saved.emit(result())"
        >
          Save
        </button>
      </div>
    </div>
  `,
  styles: [],
})
export class ProfileInfoDialog implements OnInit {
  readonly current = input.required<SettingsState>();

  readonly saved = output<ProfileInfoResult>();

  protected readonly nameMax = NAME_MAX;
  protected readonly pronounsMax = PRONOUNS_MAX;
  protected readonly bioMax = BIO_MAX;

  protected readonly name = signal('');
  protected readonly pronouns = signal('');
  protected readonly bio = signal('');
  protected readonly avatar = signal<string | null>(null);

  ngOnInit() {
    // Seeded in ngOnInit because a required input is unreadable during field initialisation.
    const current = this.current();
    this.name.set(current.displayName);
    this.pronouns.set(current.pronouns);
    this.bio.set(current.shortBio);
    this.avatar.set(current.avatarUrl);
  }

  protected readonly isDirty = computed(() => {
    const before = this.current();
    return (
      this.name() !== before.displayName ||
      this.pronouns() !== before.pronouns ||
      this.bio() !== before.shortBio ||
      this.avatar() !== before.avatarUrl
    );
  });

  protected readonly result = computed<ProfileInfoResult>(() => ({
    displayName: this.name().trim(),
    pronouns: this.pronouns().trim(),
    shortBio: this.bio(),
    avatarUrl: this.avatar() ?? '',
  }));

  protected onName(value: string) {
    this.name.set(value.slice(0, NAME_MAX));
  }

  protected onPronouns(value: string) {
    this.pronouns.set(value.slice(0, PRONOUNS_MAX));
  }

  /** Inlined rather than uploaded, matching the data-URL approach the cover already uses. */
  protected pickPhoto() {
    const picker = document.createElement('input');
    picker.type = 'file';
    picker.accept = 'image/*';

    picker.onchange = () => {
      const file = picker.files?.[0];
      if (!file) return;

      const reader = new FileReader();
      reader.onload = () => this.avatar.set(String(reader.result));
      reader.readAsDataURL(file);
    };

    picker.click();
  }
}