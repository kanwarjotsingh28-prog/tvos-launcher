export type SpatialDirection = 'ArrowUp' | 'ArrowDown' | 'ArrowLeft' | 'ArrowRight';

/**
 * Moves DOM focus spatially between interactive controls inside an active TV overlay
 * so every button and slider in Control Center / Modals is 100% navigable via D-Pad remote.
 */
export function handleOverlaySpatialNav(
  containerSelector: string,
  key: string
): boolean {
  const container = document.querySelector(containerSelector);
  if (!container) return false;

  const focusables = Array.from(
    container.querySelectorAll<HTMLElement>(
      'button:not([disabled]), input[type="range"]:not([disabled])'
    )
  ).filter((el) => {
    const rect = el.getBoundingClientRect();
    return rect.width > 0 && rect.height > 0;
  });

  if (focusables.length === 0) return false;

  const active = document.activeElement as HTMLElement | null;
  const currentIndex = active ? focusables.indexOf(active) : -1;

  // Handle Enter / Space on focused element
  if (key === 'Enter' || key === ' ') {
    if (currentIndex >= 0) {
      focusables[currentIndex].click();
      return true;
    }
    focusables[0].focus();
    return true;
  }

  if (
    key !== 'ArrowUp' &&
    key !== 'ArrowDown' &&
    key !== 'ArrowLeft' &&
    key !== 'ArrowRight'
  ) {
    return false;
  }

  // If a range slider is focused, Left/Right adjusts its value
  if (
    currentIndex >= 0 &&
    focusables[currentIndex] instanceof HTMLInputElement &&
    (focusables[currentIndex] as HTMLInputElement).type === 'range' &&
    (key === 'ArrowLeft' || key === 'ArrowRight')
  ) {
    const input = focusables[currentIndex] as HTMLInputElement;
    const step = 5;
    const currentVal = Number(input.value);
    const min = Number(input.min || 0);
    const max = Number(input.max || 100);
    const nextVal =
      key === 'ArrowRight'
        ? Math.min(max, currentVal + step)
        : Math.max(min, currentVal - step);

    const nativeSetter = Object.getOwnPropertyDescriptor(
      HTMLInputElement.prototype,
      'value'
    )?.set;
    nativeSetter?.call(input, String(nextVal));
    input.dispatchEvent(new Event('input', { bubbles: true }));
    input.dispatchEvent(new Event('change', { bubbles: true }));
    return true;
  }

  if (currentIndex < 0) {
    focusables[0].focus();
    return true;
  }

  const currentRect = focusables[currentIndex].getBoundingClientRect();
  const cx = currentRect.left + currentRect.width / 2;
  const cy = currentRect.top + currentRect.height / 2;

  let bestEl: HTMLElement | null = null;
  let bestScore = Number.POSITIVE_INFINITY;

  for (const candidate of focusables) {
    if (candidate === focusables[currentIndex]) continue;
    const rect = candidate.getBoundingClientRect();
    const tx = rect.left + rect.width / 2;
    const ty = rect.top + rect.height / 2;
    const dx = tx - cx;
    const dy = ty - cy;

    const isMatch =
      (key === 'ArrowRight' && dx > 6) ||
      (key === 'ArrowLeft' && dx < -6) ||
      (key === 'ArrowDown' && dy > 6) ||
      (key === 'ArrowUp' && dy < -6);

    if (!isMatch) continue;

    // Weight primary axis distance lower than cross-axis misalignment
    const primary =
      key === 'ArrowLeft' || key === 'ArrowRight' ? Math.abs(dx) : Math.abs(dy);
    const secondary =
      key === 'ArrowLeft' || key === 'ArrowRight' ? Math.abs(dy) : Math.abs(dx);
    const score = primary + secondary * 2.2;

    if (score < bestScore) {
      bestScore = score;
      bestEl = candidate;
    }
  }

  if (bestEl) {
    bestEl.focus();
    bestEl.scrollIntoView({ block: 'nearest', behavior: 'smooth' });
    return true;
  }

  return false;
}
