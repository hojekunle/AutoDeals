import { isPlatformBrowser } from '@angular/common';
import {
  Component,
  ElementRef,
  PLATFORM_ID,
  computed,
  effect,
  inject,
  input,
  signal,
  viewChild,
} from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { carImages } from '../../utils/car-images';

@Component({
  selector: 'app-image-gallery',
  standalone: true,
  imports: [MatIconModule],
  templateUrl: './image-gallery.html',
  styleUrl: './image-gallery.scss',
})
export class ImageGalleryComponent {
  private readonly platformId = inject(PLATFORM_ID);

  readonly imagesInput = input<string[] | null | undefined>([], { alias: 'images' });
  readonly alt = input('Vehicle photo');
  readonly compact = input(false);

  readonly activeIndex = signal(0);
  private readonly thumbsEl = viewChild<ElementRef<HTMLElement>>('thumbs');

  readonly images = computed(() => carImages(this.imagesInput()));
  readonly current = computed(() => this.images()[this.activeIndex()] ?? this.images()[0]);

  constructor() {
    effect(() => {
      this.imagesInput();
      this.activeIndex.set(0);
    });

    effect(() => {
      if (!isPlatformBrowser(this.platformId)) return;
      const index = this.activeIndex();
      const strip = this.thumbsEl()?.nativeElement;
      if (!strip) return;
      const thumb = strip.querySelectorAll<HTMLElement>('[data-thumb]')[index];
      thumb?.scrollIntoView({ behavior: 'smooth', inline: 'center', block: 'nearest' });
    });
  }

  prev(event?: Event): void {
    event?.stopPropagation();
    event?.preventDefault();
    const len = this.images().length;
    if (len <= 1) return;
    this.activeIndex.update((i) => (i - 1 + len) % len);
  }

  next(event?: Event): void {
    event?.stopPropagation();
    event?.preventDefault();
    const len = this.images().length;
    if (len <= 1) return;
    this.activeIndex.update((i) => (i + 1) % len);
  }

  select(index: number, event?: Event): void {
    event?.stopPropagation();
    event?.preventDefault();
    this.activeIndex.set(index);
  }

  onImgError(event: Event): void {
    const el = event.target as HTMLImageElement;
    const fallback = carImages([])[0];
    if (el.src !== fallback) {
      el.src = fallback;
    }
  }
}
