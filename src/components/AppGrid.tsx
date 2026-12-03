import React from 'react';
import { ChevronDown, CloudSun, Cpu, Globe, Home, Pin, Sparkles } from 'lucide-react';
import { GlassStyle, TvApp } from '../types/launcher';
import { AppIconTile } from './AppIcons';

interface AppGridProps {
  isOpen: boolean;
  apps: TvApp[];
  dockAppIds: string[];
  focusedIndex: number;
  isZoneFocused: boolean;
  glassStyle: GlassStyle;
  ramCleanNote: string | null;
  onClose: () => void;
  onFocusApp: (index: number) => void;
  onLaunchApp: (app: TvApp) => void;
  onTogglePinToDock: (appId: string) => void;
  onCleanMemory: () => void;
}

export const AppGrid: React.FC<AppGridProps> = ({
  isOpen,
  apps,
  dockAppIds,
  focusedIndex,
  isZoneFocused,
  glassStyle,
  ramCleanNote,
  onClose,
  onFocusApp,
  onLaunchApp,
  onTogglePinToDock,
  onCleanMemory,
}) => {
  if (!isOpen) return null;

  const glassClass =
    glassStyle === 'liquid'
      ? 'glass-liquid'
      : glassStyle === 'frosted'
        ? 'glass-frosted'
        : 'glass-oled';

  const now = new Date();
  const londonTime = now.toLocaleTimeString('en-GB', {
    timeZone: 'Europe/London',
    hour: '2-digit',
    minute: '2-digit',
  });
  const tokyoTime = now.toLocaleTimeString('en-US', {
    timeZone: 'Asia/Tokyo',
    hour: '2-digit',
    minute: '2-digit',
    hour12: false,
  });

  return (
    <div className="fixed inset-0 z-40 flex flex-col bg-black/60 backdrop-blur-2xl animate-[fadeIn_220ms_ease-out]">
      <div className="flex items-center justify-between px-8 md:px-14 pt-7 pb-4">
        <div>
          <h2 className="text-xl md:text-2xl font-bold tracking-tight text-white">
            Widgets & All Apps
          </h2>
          <p className="text-xs text-white/55 mt-0.5">
            Press Up or Backspace to return to Home • Click pin icon to customize Dock
          </p>
        </div>
        <button
          type="button"
          onClick={onClose}
          className="pill-glass flex items-center gap-2 rounded-full px-4 py-2 text-xs font-semibold text-white hover:bg-white/20 transition cursor-pointer"
        >
          <ChevronDown className="w-4 h-4" />
          Back to Home
        </button>
      </div>

      <div className="no-scrollbar flex-1 overflow-y-auto px-8 md:px-14 pb-14 space-y-8">
        {/* Widgets Row */}
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
          <div className={`${glassClass} rounded-3xl p-5 flex flex-col justify-between`}>
            <div className="flex items-center justify-between text-white/70 text-xs font-medium">
              <span>Weather</span>
              <CloudSun className="w-5 h-5 text-amber-300" />
            </div>
            <div className="mt-4">
              <div className="text-3xl font-bold text-white">22°</div>
              <div className="text-xs text-white/65 mt-0.5">Clear Evening • AQI 28</div>
            </div>
          </div>

          <div className={`${glassClass} rounded-3xl p-5 flex flex-col justify-between`}>
            <div className="flex items-center justify-between text-white/70 text-xs font-medium">
              <span>World Clock</span>
              <Globe className="w-5 h-5 text-sky-300" />
            </div>
            <div className="mt-4 grid grid-cols-2 gap-3 text-sm">
              <div>
                <div className="text-white/55 text-[11px]">London</div>
                <div className="font-semibold text-white tabular-nums">{londonTime}</div>
              </div>
              <div>
                <div className="text-white/55 text-[11px]">Tokyo</div>
                <div className="font-semibold text-white tabular-nums">{tokyoTime}</div>
              </div>
            </div>
          </div>

          <div className={`${glassClass} rounded-3xl p-5 flex flex-col justify-between`}>
            <div className="flex items-center justify-between text-white/70 text-xs font-medium">
              <span>Living Room</span>
              <Home className="w-5 h-5 text-emerald-300" />
            </div>
            <div className="mt-4 flex items-center justify-between">
              <div>
                <div className="text-base font-semibold text-white">Cinema Scene</div>
                <div className="text-xs text-white/60">Lights 20% • Soundbar eARC</div>
              </div>
            </div>
          </div>

          <button
            type="button"
            onClick={onCleanMemory}
            className={`${glassClass} rounded-3xl p-5 flex flex-col justify-between text-left hover:scale-[1.02] transition cursor-pointer`}
          >
            <div className="flex items-center justify-between text-white/70 text-xs font-medium">
              <span>CleanYourTV</span>
              <Cpu className="w-5 h-5 text-violet-300" />
            </div>
            <div className="mt-4">
              <div className="text-base font-semibold text-white flex items-center gap-1.5">
                <Sparkles className="w-4 h-4 text-violet-300" />
                {ramCleanNote ?? 'Optimize Memory'}
              </div>
              <div className="text-xs text-white/60 mt-0.5">1.4 GB cached • Tap to boost</div>
            </div>
          </button>
        </div>

        {/* Full App Grid */}
        <div>
          <h3 className="text-sm font-semibold uppercase tracking-wider text-white/60 mb-4">
            Installed Applications ({apps.length})
          </h3>
          <div className="grid grid-cols-3 sm:grid-cols-4 md:grid-cols-5 lg:grid-cols-6 gap-5 md:gap-6">
            {apps.map((app, idx) => {
              const isFocused = isZoneFocused && idx === focusedIndex;
              const isPinned = dockAppIds.includes(app.id);
              return (
                <div key={app.id} className="group relative flex flex-col items-center">
                  <button
                    type="button"
                    onClick={() => onLaunchApp(app)}
                    onMouseEnter={() => onFocusApp(idx)}
                    className={`relative w-full aspect-[16/10] rounded-[18px] overflow-hidden cursor-pointer outline-none transition-all duration-300 ${
                      isFocused
                        ? 'scale-110 -translate-y-1 ring-2 ring-white shadow-[0_20px_38px_rgba(0,0,0,0.65)] z-10'
                        : 'ring-1 ring-white/15 opacity-90 hover:opacity-100'
                    }`}
                  >
                    <AppIconTile appId={app.id} iconBase64={app.iconBase64} appName={app.name} />
                    <div className="pointer-events-none absolute inset-0 tv-specular opacity-40" />
                  </button>

                  <button
                    type="button"
                    onClick={(e) => {
                      e.stopPropagation();
                      onTogglePinToDock(app.id);
                    }}
                    title={isPinned ? 'Pinned in Dock' : 'Pin to Dock'}
                    className={`absolute top-2 right-2 z-20 p-1.5 rounded-full backdrop-blur-md transition cursor-pointer ${
                      isPinned
                        ? 'bg-sky-500/80 text-white'
                        : 'bg-black/45 text-white/60 opacity-0 group-hover:opacity-100 hover:text-white'
                    }`}
                  >
                    <Pin className="w-3 h-3" />
                  </button>

                  <span
                    className={`mt-2.5 text-xs font-medium tracking-tight transition-colors ${
                      isFocused ? 'text-white' : 'text-white/75'
                    }`}
                  >
                    {app.name}
                  </span>
                </div>
              );
            })}
          </div>
        </div>
      </div>
    </div>
  );
};
