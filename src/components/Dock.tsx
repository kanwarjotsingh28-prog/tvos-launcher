import React from 'react';
import { ChevronUp } from 'lucide-react';
import { DockLayout, GlassStyle, TvApp } from '../types/launcher';
import { AppIconTile } from './AppIcons';

interface DockProps {
  apps: TvApp[];
  focusedIndex: number;
  isZoneFocused: boolean;
  glassStyle: GlassStyle;
  dockLayout: DockLayout;
  onFocusApp: (index: number) => void;
  onLaunchApp: (app: TvApp) => void;
  onToggleAppGrid: () => void;
}

export const Dock: React.FC<DockProps> = ({
  apps,
  focusedIndex,
  isZoneFocused,
  glassStyle,
  dockLayout,
  onFocusApp,
  onLaunchApp,
  onToggleAppGrid,
}) => {
  const glassClass =
    glassStyle === 'liquid'
      ? 'glass-liquid'
      : glassStyle === 'frosted'
        ? 'glass-frosted'
        : 'glass-oled';

  const isCompact = dockLayout === 'compact9';

  return (
    <section className="relative z-30 flex flex-col items-center justify-end px-6 md:px-14 pb-6 md:pb-9 mt-auto">
      {/* Upward chevron indicator above the dock matching the reel */}
      <button
        type="button"
        onClick={onToggleAppGrid}
        title="Open All Apps & Widgets (Press Down)"
        className="mb-2.5 flex items-center justify-center w-9 h-6 rounded-full text-white/55 hover:text-white hover:bg-white/10 transition-colors cursor-pointer"
      >
        <ChevronUp className="w-5 h-5 stroke-[2.4]" />
      </button>

      {/* Main Liquid Glass Dock Container */}
      <div
        className={`${glassClass} relative w-full max-w-[1160px] rounded-[30px] md:rounded-[38px] px-4 sm:px-6 md:px-8 pt-4 pb-8 md:pt-5 md:pb-9 transition-all duration-300`}
      >
        <div
          className={`grid items-center justify-items-center ${
            isCompact ? 'grid-cols-9 gap-2.5 md:gap-3.5' : 'grid-cols-6 gap-3.5 md:gap-6'
          }`}
        >
          {apps.map((app, idx) => {
            const isFocused = isZoneFocused && idx === focusedIndex;
            const isActiveApp = idx === focusedIndex;
            return (
              <div key={app.id} className="relative flex flex-col items-center w-full">
                <button
                  type="button"
                  onClick={() => onLaunchApp(app)}
                  onMouseEnter={() => onFocusApp(idx)}
                  aria-label={app.name}
                  className={`group relative w-full aspect-[16/10] rounded-[16px] md:rounded-[20px] overflow-hidden cursor-pointer outline-none transition-all duration-300 ${
                    isFocused
                      ? 'scale-[1.16] -translate-y-1.5 ring-2 ring-white/90 shadow-[0_22px_40px_rgba(0,0,0,0.65),0_0_25px_rgba(255,255,255,0.18)] z-20'
                      : isActiveApp
                        ? 'scale-[1.04] ring-1 ring-white/45 shadow-[0_12px_24px_rgba(0,0,0,0.45)] z-10'
                        : 'opacity-90 ring-1 ring-white/15 shadow-[0_10px_22px_rgba(0,0,0,0.38)] hover:opacity-100'
                  }`}
                  style={{ transitionTimingFunction: 'cubic-bezier(0.22, 1, 0.36, 1)' }}
                >
                  <AppIconTile appId={app.id} iconBase64={app.iconBase64} appName={app.name} />
                  {/* Liquid glass specular sheen */}
                  <div
                    className={`pointer-events-none absolute inset-0 tv-specular transition-opacity duration-300 ${
                      isFocused ? 'opacity-100' : 'opacity-35 group-hover:opacity-70'
                    }`}
                  />
                </button>

                {/* Focused app label directly below tile — just like "Apple TV" in the reel */}
                <span
                  className={`pointer-events-none absolute -bottom-6 md:-bottom-7 whitespace-nowrap text-[12px] md:text-[13px] font-medium tracking-tight transition-all duration-200 ${
                    isFocused
                      ? 'opacity-100 translate-y-0 text-white drop-shadow'
                      : 'opacity-0 -translate-y-1 text-white/70'
                  }`}
                >
                  {app.name}
                </span>
              </div>
            );
          })}
        </div>
      </div>
    </section>
  );
};
