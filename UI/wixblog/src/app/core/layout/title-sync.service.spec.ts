import { Component } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';

import { DEFAULT_PAGE_TITLE, TitleSyncService } from './title-sync.service';
import { ShellStore } from './shell.store';

describe('TitleSyncService', () => {
  const shell = () => TestBed.inject(ShellStore);

  async function boot(routes: Parameters<typeof provideRouter>[0]) {
    TestBed.resetTestingModule();
    await TestBed.configureTestingModule({ providers: [provideRouter(routes)] }).compileComponents();

    TestBed.inject(TitleSyncService).initTitleListener();
    await TestBed.inject(Router).navigated;
    return TestBed.inject(Router);
  }

  it('falls back when no route declares a title', async () => {
    await boot([{ path: '', component: Blank }]);

    expect(shell().pageTitle()).toBe(DEFAULT_PAGE_TITLE);
  });

  it('reads the title from the deepest route that declares one', async () => {
    await boot([
      {
        path: '',
        data: { pageTitle: 'Outer' },
        children: [{ path: 'child', data: { pageTitle: 'Inner' }, component: Blank }],
      },
    ]);
    await TestBed.inject(Router).navigate(['/child']);

    expect(shell().pageTitle()).toBe('Inner');
  });

  it('keeps an outer title when the child declares none', async () => {
    await boot([
      {
        path: '',
        data: { pageTitle: 'Outer' },
        children: [{ path: 'child', component: Blank }],
      },
    ]);
    await TestBed.inject(Router).navigate(['/child']);

    expect(shell().pageTitle()).toBe('Outer');
  });

  it('resolves a param token against an ancestor route', async () => {
    await boot([
      {
        path: 'post/:slug',
        data: { pageTitle: ':slug' },
        children: [{ path: '', component: Blank }],
      },
    ]);
    await TestBed.inject(Router).navigate(['/post/hello-world']);

    expect(shell().pageTitle()).toBe('hello-world');
  });

  it('interpolates params inside a longer title', async () => {
    await boot([
      {
        path: 'post/:slug',
        data: { pageTitle: 'Story: :slug' },
        children: [{ path: '', component: Blank }],
      },
    ]);
    await TestBed.inject(Router).navigate(['/post/hello-world']);

    expect(shell().pageTitle()).toBe('Story: hello-world');
  });

  it('leaves an unmatched token in place rather than blanking it', async () => {
    await boot([
      {
        path: 'post/:slug',
        data: { pageTitle: ':other' },
        children: [{ path: '', component: Blank }],
      },
    ]);
    await TestBed.inject(Router).navigate(['/post/hello-world']);

    expect(shell().pageTitle()).toBe(':other');
  });

  it('ignores a blank title', async () => {
    await boot([{ path: '', data: { pageTitle: '   ' }, component: Blank }]);

    expect(shell().pageTitle()).toBe(DEFAULT_PAGE_TITLE);
  });
});

@Component({ template: '' })
class Blank {}