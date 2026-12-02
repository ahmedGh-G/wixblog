import {
  afterNextRender,
  ChangeDetectionStrategy,
  Component,
  computed,
  ElementRef,
  inject,
  input,
  OnDestroy,
  output,
  signal,
  viewChild,
} from '@angular/core';
import type EditorJS from '@editorjs/editorjs';
import type { OutputData } from '@editorjs/editorjs';

import { MyStoriesStore } from '@features/my-stories/data/my-stories.store';

import { EditorInlineToolbar } from './editor-inline-toolbar.component';
import { NewStoryPreview, type PreviewCategory } from './new-story-preview.component';
import { loadEditorTools } from '../data/editor-tools';
import { EditorSessionService } from '../data/editor-session.service';
import { EditorApiService } from '../services/editor-api.service';
import { EditorStateService } from '../services/editor-state.service';

const CATEGORIES: readonly PreviewCategory[] = [
  { slug: 'technology', name: 'Technology' },
  { slug: 'life', name: 'Life' },
  { slug: 'self-improvement', name: 'Self Improvement' },
  { slug: 'media', name: 'Media' },
  { slug: 'culture', name: 'Culture' },
];

const MAX_TITLE = 140;

/**
 * The whole authoring surface, shared by the create and edit pages.
 *
 * `NewStoryPage` and `StoryEditorPage` are thin route wrappers around this; the editor
 * logic lives here exactly once so the two cannot drift. `mode` only decides whether a
 * story is loaded before the editor mounts — everything after that is identical.
 */
@Component({
  selector: 'app-story-editor',
  imports: [EditorInlineToolbar, NewStoryPreview],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (loadError(); as message) {
      <section
        data-section="Load error"
        class="text-muted-foreground grid min-h-dvh place-items-center px-6 text-center"
      >
        <div>
          <h1 class="text-2xl font-bold tracking-tight text-foreground">
            That story could not be opened
          </h1>
          <p class="mt-2 text-sm">{{ message }}</p>
        </div>
      </section>
    } @else if (!session.isPreviewVisible()) {
      <section class="bg-background flex min-h-dvh flex-col">
        <div class="flex flex-1 flex-col items-center px-6 py-12">
          <section data-section="Cover image section" class="mb-6 w-full max-w-4xl">
            @if (session.coverUploading()) {
              <div class="bg-muted animate-pulse aspect-[21/9] w-full"></div>
            } @else if (state.coverImageUrl(); as cover) {
              <div
                #coverViewport
                class="relative aspect-[21/9] w-full cursor-grab touch-none overflow-hidden select-none"
                [class.cursor-grabbing]="coverDragging()"
                (pointerdown)="startCoverDrag($event)"
                (pointermove)="moveCoverDrag($event)"
                (pointerup)="endCoverDrag($event)"
                (pointercancel)="endCoverDrag($event)"
              >
                <img
                  [src]="cover"
                  alt="Story cover"
                  draggable="false"
                  class="pointer-events-none absolute inset-0 size-full object-cover"
                  [style.transform]="
                    'translate3d(0,' + coverOffsetY() + 'px,0) scale(' + coverScale + ')'
                  "
                />
              </div>
              <button
                type="button"
                class="text-muted-foreground hover:text-foreground mt-2 text-sm underline underline-offset-4 transition-colors"
                (click)="removeCoverImage()"
              >
                Remove cover image
              </button>
            } @else {
              <div
                class="bg-muted text-muted-foreground grid aspect-[21/9] w-full place-items-center border border-dashed border-border px-6 text-center text-sm"
              >
                Select a cover image for your story to make it more inviting to readers
              </div>
            }

            @if (session.coverError(); as message) {
              <p class="text-destructive mt-2 text-sm">{{ message }}</p>
            }
          </section>

          <input
            #titleInput
            type="text"
            placeholder="Title"
            aria-label="Story title"
            class="w-full max-w-2xl border-0 bg-transparent text-4xl font-bold tracking-tight outline-none placeholder:text-muted-foreground focus:ring-0"
            [value]="state.title()"
            (input)="onTitle($any($event.target).value)"
          />

          <p class="text-muted-foreground mt-3 w-full max-w-2xl text-sm">
            {{ state.title().length }}/{{ maxTitle }} &middot; {{ state.wordCount() }} words
          </p>

          <app-editor-inline-toolbar
            class="mt-8"
            (image)="pickImage()"
            (bold)="wrapInline('bold')"
            (italic)="wrapInline('italic')"
            (heading)="insertHeading()"
            (quote)="insertQuote()"
            (separator)="insertSeparator()"
          />

          <div #editorHost class="codex-editor mt-8 w-full max-w-2xl"></div>
        </div>
      </section>
    } @else {
      <app-new-story-preview
        [categories]="categories"
        [maxTitle]="maxTitle"
        [publishing]="publishing()"
        [error]="publishError()"
        (backToEditor)="session.backToEditor()"
        (publishNow)="publishNow()"
      />
    }
  `,
  styles: [
    `
      /* Required for @apply inside a component stylesheet with Tailwind v4. */
      @reference '../../../../styles.scss';

      :host ::ng-deep .codex-editor__redactor {
        padding-bottom: 40vh;
      }
      :host ::ng-deep .ce-block__content,
      :host ::ng-deep .cdx-block {
        max-width: none;
      }

      /* Editor.js plugins ship their own class names; align them with the theme. */
      :host ::ng-deep .ce-header {
        @apply font-bold tracking-tight;
      }
      :host ::ng-deep .ce-paragraph {
        @apply text-lg leading-relaxed;
      }
      :host ::ng-deep .cdx-quote {
        @apply border-s-4 border-border text-muted-foreground italic;
      }
      :host ::ng-deep .ce-delimiter {
        @apply text-center text-2xl text-muted-foreground;
      }
      :host ::ng-deep .cdx-list {
        @apply my-3 pl-6;
      }
      :host ::ng-deep .cdx-list__item {
        @apply my-1;
      }
      :host ::ng-deep .cdx-mark {
        @apply bg-brand/20 rounded-sm px-0.5;
      }
      :host ::ng-deep .cdx-inline-code {
        @apply bg-muted rounded px-1 py-0.5 font-mono text-[0.9em];
      }
      :host ::ng-deep .ce-code__code {
        @apply bg-muted text-foreground overflow-x-auto rounded-lg p-4 font-mono text-sm;
      }
      :host ::ng-deep .ce-toolbar__plus,
      :host ::ng-deep .ce-toolbar__settings-btn {
        @apply text-muted-foreground rounded;
      }
      :host ::ng-deep .ce-popover,
      :host ::ng-deep .ce-popover-item__icon {
        @apply bg-popover text-popover-foreground rounded;
      }
      :host ::ng-deep .ce-popover-item:hover,
      :host ::ng-deep .ce-popover-item--hovered {
        @apply bg-accent;
      }
      :host ::ng-deep .cdx-warning {
        @apply rounded-md border border-border bg-muted px-4 py-3;
      }
      :host ::ng-deep table.table {
        @apply w-full border-collapse text-left text-sm;
      }
      :host ::ng-deep table.table td,
      :host ::ng-deep table.table th {
        @apply border border-border px-3 py-2;
      }
      :host ::ng-deep table.table tr:first-child td {
        @apply bg-muted font-semibold;
      }
      :host ::ng-deep .embed-tool {
        @apply mx-auto w-full;
      }
    `,
  ],
})
export class StoryEditor implements OnDestroy {
  readonly mode = input<'create' | 'edit'>('create');
  /** Required when `mode` is 'edit'; ignored otherwise. */
  readonly storyId = input<string | null>(null);
  readonly published = output<void>();

  protected readonly state = inject(EditorStateService);
  protected readonly session = inject(EditorSessionService);
  private readonly myStories = inject(MyStoriesStore);
  protected readonly publishing = signal(false);
  protected readonly publishError = signal<string | null>(null);
  protected readonly loadError = signal<string | null>(null);
  protected readonly coverDragging = signal(false);
  protected readonly coverOffsetY = signal(0);
  protected readonly maxTitle = MAX_TITLE;
  protected readonly coverScale = COVER_SCALE;
  protected readonly categories = CATEGORIES;
  private readonly api = inject(EditorApiService);
  private readonly editorHost = viewChild.required<ElementRef<HTMLElement>>('editorHost');
  private readonly coverViewport = viewChild.required<ElementRef<HTMLElement>>('coverViewport');
  private editor: EditorJS | null = null;
  private dragOrigin = { clientY: 0, offsetY: 0 };

  constructor() {
    afterNextRender(() => void this.boot());
  }

  ngOnDestroy() {
    this.session.reset();
    this.destroy();
  }

  protected onTitle(value: string) {
    this.state.setTitle(value.slice(0, MAX_TITLE));
  }

  /**
   * The draft must be settled in the store before Editor.js constructs, otherwise the
   * editor mounts empty and then visibly jumps to the blocks it was supposed to open with.
   */
  private async boot() {
    if (this.mode() === 'edit') {
      const id = this.storyId();
      if (!id) {
        this.loadError.set('No story id was provided in the URL.');
        return;
      }

      // Until the story lands, the store still holds the previously open draft. Publishing
      // during that window would submit the wrong story.
      this.session.loading.set(true);

      try {
        this.state.loadDraft(await this.api.loadStory(id));
        this.resetCoverCrop();
      } catch (error: unknown) {
        this.loadError.set(
          error instanceof Error && error.message === 'Story not found.'
            ? 'This story may have been deleted.'
            : 'The server could not be reached.',
        );
        return;
      } finally {
        this.session.loading.set(false);
      }
    } else {
      // The state service is root-provided and holds a single draft, so without this the
      // new-story route would inherit whatever story was open immediately before it.
      this.state.reset();
      this.resetCoverCrop();
    }

    await this.mount();
  }

  /** Triggers a hidden file input, pipes the file to the mock endpoint, inserts a block. */
  protected pickImage() {
    const picker = document.createElement('input');
    picker.type = 'file';
    picker.accept = 'image/*';

    picker.onchange = async () => {
      const file = picker.files?.[0];
      if (!file) return;

      try {
        const uploaded = await this.api.uploadInlineImage(file);
        await this.editor?.blocks.insert(uploaded.block.type, uploaded.block.data, {});
      } catch {
        this.publishError.set('Could not upload that image.');
      }
    };

    picker.click();
  }

  protected removeCoverImage() {
    this.state.setCoverImage(null);
    this.session.coverError.set(null);
    this.resetCoverCrop();
  }

  protected startCoverDrag(event: PointerEvent) {
    this.coverViewport().nativeElement.setPointerCapture(event.pointerId);
    this.dragOrigin = {
      clientY: event.clientY,
      offsetY: this.coverOffsetY(),
    };
    this.coverDragging.set(true);
  }

  protected moveCoverDrag(event: PointerEvent) {
    if (!this.coverDragging()) return;

    const viewport = this.coverViewport().nativeElement;
    const bounds = (viewport.offsetHeight * (COVER_SCALE - 1)) / 2;

    this.coverOffsetY.set(
      clamp(this.dragOrigin.offsetY + event.clientY - this.dragOrigin.clientY, -bounds, bounds),
    );
  }

  protected endCoverDrag(event: PointerEvent) {
    const viewport = this.coverViewport().nativeElement;
    // The browser implicitly releases capture on pointerup, which would make an
    // unconditional release throw.
    if (viewport.hasPointerCapture(event.pointerId)) {
      viewport.releasePointerCapture(event.pointerId);
    }
    this.coverDragging.set(false);
  }

  /**
   * Editor.js exposes no command API for inline marks — `inlineToolbar` only opens and
   * closes. Marks are applied through the document execCommand instead, which is what the
   * underlying contenteditable actually honours.
   */
  protected wrapInline(command: 'bold' | 'italic' | 'formatBlock') {
    const value = command === 'formatBlock' ? '<h2>' : undefined;
    document.execCommand(command, false, value);
  }

  protected insertSeparator() {
    // 'delimiter' ships with Editor.js core, so no extra tool has to be registered.
    void this.editor?.blocks.insert('delimiter', {}, this.insertPosition());
  }

  protected insertHeading() {
    void this.editor?.blocks.insert('header', { text: '', level: 2 }, this.insertPosition());
  }

  protected insertQuote() {
    void this.editor?.blocks.insert(
      'quote',
      { text: '', caption: '', alignment: 'left' },
      this.insertPosition(),
    );
  }

  protected publishNow() {
    if (!this.state.isValidForPublishing()) return;

    this.publishing.set(true);
    this.publishError.set(null);

    const draft = this.state.snapshot();

    this.api.publishStory(draft.id, draft).then(
      () => {
        // Finishing the editor files the story as a draft in the author's collection.
        // Asking for publication is a separate, explicit step from the stories list, so
        // nothing here marks it as submitted.
        this.myStories.addDraft({
          id: draft.id,
          title: draft.title,
          slug: this.slugify(draft.title),
          thumbnailUrl: draft.coverImageUrl ?? '',
          wordCount: this.state.wordCount(),
          updatedAt: 'just now',
          status: 'DRAFT',
          publication: draft.publicationSlug,
          submittedAt: null,
          blocks: draft.content.blocks,
        });
        this.publishing.set(false);
        this.publishError.set(null);
        this.published.emit();
      },
      (error: unknown) => {
        this.publishing.set(false);
        this.publishError.set(error instanceof Error ? error.message : 'Could not publish.');
      },
    );
  }

  /** Mirrors the slug rule `EditorApiService.publishStory` applies server-side. */
  private slugify(title: string) {
    return title
      .trim()
      .toLowerCase()
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/^-+|-+$/g, '');
  }

  private insertPosition() {
    const at = this.editor?.blocks.getCurrentBlockIndex();
    return typeof at === 'number' ? { at } : {};
  }

  /**
   * Editor.js and every plugin touch `window` at module-evaluation time, so neither may
   * be part of the SSR bundle. Both are pulled in through dynamic imports inside this
   * browser-only lifecycle hook rather than static top-level imports.
   *
   * Registering the plugins also fixes toolbar buttons that were previously inserting
   * stubs: `delimiter`, `quote`, `header` and `image` are not part of Editor.js core,
   * so without `tools` the editor logged
   * `Tool «delimiter» is not found. Check 'tools' property` and inserted an empty block.
   */
  private async mount() {
    const el = this.editorHost().nativeElement;
    if (!el) return;

    const [{ default: EditorJsCtor }, tools] = await Promise.all([
      import('@editorjs/editorjs'),
      loadEditorTools(),
    ]);

    const draft = this.state.snapshot();

    this.editor = new EditorJsCtor({
      holder: el,
      data: { time: draft.content.time, blocks: draft.content.blocks },

      // Block tools: available from Editor.js's built-in plus-block menu.
      tools,

      // Editor.js's own selection toolbar is off. It pops up over the text on every
      // selection, which duplicates the custom bar in prototyping/editor/interractive-bar.png.
      // Inline marks are applied from that bar instead, via document.execCommand.
      inlineToolbar: false,

      placeholder: 'Tell your story...',
      onReady: () => this.sync(),
      onChange: () => this.sync(),
    });
  }

  private destroy() {
    if (!this.editor) return;
    this.editor.destroy();
    this.editor = null;
  }

  private resetCoverCrop() {
    this.coverOffsetY.set(0);
  }

  private sync() {
    void this.editor?.save().then((output: OutputData) => {
      this.state.updateDraftContent({
        time: output.time ?? Date.now(),
        blocks: output.blocks.map((b) => ({
          id: String(b.id ?? ''),
          type: b.type,
          data: b.data as Record<string, unknown>,
        })),
      });
    });
  }
}

/**
 * The banner clips to a fixed 21:9 box, and an image at exact `object-cover` scale fills
 * it precisely, leaving nothing to pan. A fixed overscan is what creates that headroom;
 * there is deliberately no user-facing zoom control.
 */
const COVER_SCALE = 1.2;

const clamp = (value: number, min: number, max: number) => Math.min(Math.max(value, min), max);