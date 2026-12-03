import React, { useEffect, useRef } from 'react';
import { HeroItem } from '../types/launcher';
import { HeroArtwork } from './HeroArtwork';

interface TopShelfProps {
  shelfTitle: string;
  items: HeroItem[];
  focusedIndex: number;
  isZoneFocused: boolean;
  onFocusItem: (index: number) => void;
  onSelectItem: (item: HeroItem) => void;
}

export const TopShelf: React.FC<TopShelfProps> = ({
  shelfTitle,
  items,
  focusedIndex,
  isZoneFocused,
  onFocusItem,
  onSelectItem,
}) => {
  const scrollRef = useRef<HTMLDivElement>(null);
  const cardRefs = useRef<(HTMLButtonElement | null)[]>([]);

  useEffect(() => {
    const activeCard = cardRefs.current[focusedIndex];
    if (activeCard && scrollRef.current) {
      activeCard.scrollIntoView({
        behavior: 'smooth',
        inline: 'nearest',
        block: 'nearest',
      });
    }
  }, [focusedIndex, items]);

  return (
    <section className="relative z-20 flex flex-col justify-center px-8 md:px-14 mt-2 md:mt-4">
      <div className="flex items-center justify-between mb-3 md:mb-4">
        <h2 className="text-[17px] md:text-[21px] font-semibold tracking-tight text-white/90 drop-shadow-sm transition-all duration-300">
          {shelfTitle}
        </h2>
        {items.length > 2 && (
          <div className="flex items-center gap-1.5 pr-1">
            {items.map((item, idx) => (
              <span
                key={item.id}
                className={`h-1.5 rounded-full transition-all duration-300 ${
                  idx === focusedIndex && isZoneFocused
                    ? 'w-5 bg-white'
                    : idx === focusedIndex
                      ? 'w-3 bg-white/55'
                      : 'w-1.5 bg-white/25'
                }`}
              />
            ))}
          </div>
        )}
      </div>

      {/* Horizontal Top Shelf Carousel: 2 prominent Hero Cards visible just like the reel */}
      <div
        ref={scrollRef}
        className="no-scrollbar flex items-stretch gap-5 md:gap-7 overflow-x-auto py-3 px-1 -mx-1 scroll-smooth"
      >
        {items.map((item, idx) => {
          const isFocused = isZoneFocused && idx === focusedIndex;
          return (
            <button
              key={item.id}
              ref={(el) => {
                cardRefs.current[idx] = el;
              }}
              type="button"
              onClick={() => onSelectItem(item)}
              onMouseEnter={() => onFocusItem(idx)}
              className={`group relative shrink-0 w-[calc(50%-10px)] md:w-[calc(50%-14px)] min-w-[290px] aspect-[16/9] rounded-[22px] md:rounded-[26px] overflow-hidden text-left cursor-pointer outline-none transition-all duration-300 ${
                isFocused
                  ? 'scale-[1.035] -translate-y-1 ring-2 ring-white/85 shadow-[0_26px_60px_rgba(0,0,0,0.75),0_0_40px_rgba(255,255,255,0.12)] z-10'
                  : 'opacity-95 ring-1 ring-white/15 shadow-[0_16px_40px_rgba(0,0,0,0.55)] hover:opacity-100'
              }`}
              style={{ transitionTimingFunction: 'cubic-bezier(0.22, 1, 0.36, 1)' }}
            >
              <HeroArtwork item={item} />
              {/* Specular rim sheen on focus */}
              <div
                className={`pointer-events-none absolute inset-0 rounded-[22px] md:rounded-[26px] transition-opacity duration-300 tv-specular ${
                  isFocused ? 'opacity-100' : 'opacity-20 group-hover:opacity-60'
                }`}
              />
            </button>
          );
        })}
      </div>
    </section>
  );
};
