import { provideRouter } from '@angular/router';
import { TestBed } from '@angular/core/testing';

import { SettingsPage } from './settings.page';

/**
 * Asserts on the rendered dialog panel rather than on copy, because several dialog strings
 * also appear in the page rows themselves and produced a false pass.
 */
const openDialog = () => document.querySelector('[data-slot="dialog-content"]');

describe('SettingsPage dialogs', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SettingsPage],
      providers: [provideRouter([])],
    }).compileComponents();
  });

  it('renders no dialog panel until a trigger is clicked', async () => {
    const fixture = TestBed.createComponent(SettingsPage);
    fixture.detectChanges();
    await fixture.whenStable();

    expect(openDialog()).toBeNull();
  });

  it('opens the email dialog from its row', async () => {
    const fixture = TestBed.createComponent(SettingsPage);
    fixture.detectChanges();
    await fixture.whenStable();

    findButton('Edit the email address you use to sign in to Medium')!.click();
    fixture.detectChanges();
    await fixture.whenStable();

    const dialog = openDialog();
    expect(dialog).toBeTruthy();
    expect(dialog!.textContent).toContain('You can sign in to Medium with this email address.');
  });

  it('opens the profile information dialog', async () => {
    const fixture = TestBed.createComponent(SettingsPage);
    fixture.detectChanges();
    await fixture.whenStable();

    findButton('Edit your photo, name, pronouns, short bio, etc.')!.click();
    fixture.detectChanges();
    await fixture.whenStable();

    const dialog = openDialog();
    expect(dialog).toBeTruthy();
    expect(dialog!.textContent).toContain('Profile information');
    expect(dialog!.textContent).toContain('Pronouns');
  });

  it('opens the appearance dialog', async () => {
    const fixture = TestBed.createComponent(SettingsPage);
    fixture.detectChanges();
    await fixture.whenStable();

    findButton('Choose how Medium looks to you.')!.click();
    fixture.detectChanges();
    await fixture.whenStable();

    const dialog = openDialog();
    expect(dialog).toBeTruthy();
    expect(dialog!.textContent).toContain('Auto (follow system settings)');
  });

  it('opens the blocked users dialog', async () => {
    const fixture = TestBed.createComponent(SettingsPage);
    fixture.detectChanges();
    await fixture.whenStable();

    findButton('Edit the list of users you have blocked.')!.click();
    fixture.detectChanges();
    await fixture.whenStable();

    const dialog = openDialog();
    expect(dialog).toBeTruthy();
    expect(dialog!.textContent).toContain('You are not blocking any users.');
  });

  it('opens the destructive confirmation', async () => {
    const fixture = TestBed.createComponent(SettingsPage);
    fixture.detectChanges();
    await fixture.whenStable();

    findButton('Permanently delete your account and all of your content.')!.click();
    fixture.detectChanges();
    await fixture.whenStable();

    const dialog = openDialog();
    expect(dialog).toBeTruthy();
    expect(dialog!.textContent).toContain('Delete');
  });

  function findButton(label: string): HTMLButtonElement | null {
    const buttons = Array.from(document.querySelectorAll('button'));
    return buttons.find((button) => button.textContent?.includes(label)) ?? null;
  }
});