import {
  DestroyRef,
  Directive,
  ElementRef,
  inject,
  input,
  NgZone,
  OnInit,
  output,
} from '@angular/core';

/**
 * Emits when the host element scrolls into view, used as the infinite-scroll trigger.
 *
 * The observer callback runs outside Angular's zone, so re-entering it is explicit —
 * without that the CD cycle would run per intersection event rather than per scroll tick.
 */
@Directive({
  selector: '[appInfiniteScroll]',
})
export class InfiniteScroll implements OnInit {
  readonly infiniteScroll = output<void>();
  readonly infiniteScrollDisabled = input(false);
  readonly infiniteScrollRootMargin = input('400px');

  private readonly host = inject(ElementRef<HTMLElement>);
  private readonly zone = inject(NgZone);
  private readonly destroyRef = inject(DestroyRef);
  private observer: IntersectionObserver | null = null;

  ngOnInit(): void {
    if (typeof IntersectionObserver === 'undefined') return;

    this.zone.runOutsideAngular(() => {
      this.observer = new IntersectionObserver(
        (entries) => {
          if (this.infiniteScrollDisabled()) return;
          if (!entries.some((entry) => entry.isIntersecting)) return;
          this.zone.run(() => this.infiniteScroll.emit());
        },
        { rootMargin: this.infiniteScrollRootMargin() },
      );

      this.observer.observe(this.host.nativeElement);
    });

    this.destroyRef.onDestroy(() => this.observer?.disconnect());
  }
}