/** Reliable Unsplash car images used across cards, auctions, and fallbacks. */
export const CAR_IMAGE_FALLBACKS = [
  'https://images.unsplash.com/photo-1492144534655-ae79c964c9d7?auto=format&fit=crop&w=1200&q=80',
  'https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=1200&q=80',
  'https://images.unsplash.com/photo-1542362567-b07e54358753?auto=format&fit=crop&w=1200&q=80',
  'https://images.unsplash.com/photo-1552519507-da3b142c6e3d?auto=format&fit=crop&w=1200&q=80',
  'https://images.unsplash.com/photo-1617531653332-bd46c24f2068?auto=format&fit=crop&w=1200&q=80',
  'https://images.unsplash.com/photo-1606664515524-ed2f786a0bd6?auto=format&fit=crop&w=1200&q=80',
  'https://images.unsplash.com/photo-1618843479313-40f8afb4b4d8?auto=format&fit=crop&w=1200&q=80',
  'https://images.unsplash.com/photo-1583121274602-3e282f39ba1f?auto=format&fit=crop&w=1200&q=80',
] as const;

export function carImage(url: string | null | undefined, index = 0): string {
  if (url && url.trim().length > 0) {
    return url;
  }
  return CAR_IMAGE_FALLBACKS[index % CAR_IMAGE_FALLBACKS.length];
}

export function carImages(urls: string[] | null | undefined): string[] {
  const cleaned = (urls ?? []).filter((u) => !!u && u.trim().length > 0);
  return cleaned.length ? cleaned : [CAR_IMAGE_FALLBACKS[0]];
}
