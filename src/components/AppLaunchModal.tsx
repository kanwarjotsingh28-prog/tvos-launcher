import React from 'react';
import { Check, Play, Plus, Settings2, Tv, X } from 'lucide-react';
import { HeroItem, LauncherSettings, TvApp } from '../types/launcher';
import { HeroArtwork } from './HeroArtwork';
import { AppIconTile } from './AppIcons';

interface AppLaunchModalProps {
  selectedHero: HeroItem | null;
  selectedApp: TvApp | null;
  settings: LauncherSettings;
  isAndroidTv: boolean;
  onUpdateSettings: (patch: Partial<LauncherSettings>) => void;
  onOpenAndroidSettings: () => void;
  onOpenPlayStore: () => void;
  onClose: () => void;
}

export const AppLaunchModal: React.FC<AppLaunchModalProps> = ({
  selectedHero,
  selectedApp,
  settings,
  isAndroidTv,
  onUpdateSettings,
  onOpenAndroidSettings,
  onOpenPlayStore,
  onClose,
}) => {
  if (!selectedHero && !selectedApp) return null;

  const isSettingsApp = selectedApp?.id === 'settings';

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/75 backdrop-blur-2xl p-6 md:p-12"
      onClick={onClose}
    >
      <div
        data-tv-overlay="modal"
        onClick={(e) => e.stopPropagation()}
        className="glass-liquid relative w-full max-w-3xl rounded-[32px] overflow-hidden shadow-[0_32px_80px_rgba(0,0,0,0.8)]"
      >
        <button
          type="button"
          onClick={onClose}
          className="absolute top-5 right-5 z-30 w-9 h-9 rounded-full bg-black/45 hover:bg-black/65 border border-white/20 flex items-center justify-center text-white transition cursor-pointer"
        >
          <X className="w-4 h-4" />
        </button>

        {selectedHero ? (
          <div>
            <div className="relative w-full aspect-[16/9]">
              <HeroArtwork item={selectedHero} />
            </div>
            <div className="p-6 md:p-8 flex flex-col md:flex-row md:items-center justify-between gap-6 bg-black/40">
              <div className="max-w-xl">
                <div className="flex items-center gap-2 text-xs font-semibold text-white/65 mb-1.5">
                  <span>{selectedHero.genre ?? 'Featured'}</span>
                  {selectedHero.year && <span>• {selectedHero.year}</span>}
                  {selectedHero.rating && (
                    <span className="px-1.5 py-0.5 rounded bg-white/15 text-white/90 text-[10px]">
                      {selectedHero.rating}
                    </span>
                  )}
                </div>
                <h2 className="text-2xl font-bold text-white">{selectedHero.title}</h2>
                <p className="text-sm text-white/75 mt-2 leading-relaxed">
                  {selectedHero.description}
                </p>
              </div>
              <div className="flex items-center gap-3 shrink-0">
                <button
                  type="button"
                  onClick={onClose}
                  className="flex items-center gap-2 rounded-full bg-white text-slate-950 px-6 py-3 text-sm font-bold hover:scale-105 transition cursor-pointer"
                >
                  <Play className="w-4 h-4 fill-current" />
                  Watch Now
                </button>
                <button
                  type="button"
                  onClick={onClose}
                  className="flex items-center gap-2 rounded-full bg-white/15 text-white px-4 py-3 text-sm font-semibold hover:bg-white/25 transition cursor-pointer"
                >
                  <Plus className="w-4 h-4" />
                  Up Next
                </button>
              </div>
            </div>
          </div>
        ) : selectedApp && isSettingsApp ? (
          <div className="p-7 md:p-9 bg-black/45 space-y-6">
            <div className="flex items-center gap-4">
              <div className="w-16 h-11 rounded-xl overflow-hidden ring-1 ring-white/25">
                <AppIconTile appId="settings" />
              </div>
              <div>
                <h2 className="text-2xl font-bold text-white flex items-center gap-2">
                  <Settings2 className="w-5 h-5 text-sky-300" />
                  tvOS Launcher Settings
                </h2>
                <p className="text-xs text-white/60">
                  Customize Top Shelf behavior, Liquid Glass effects, and Remote hints
                </p>
              </div>
            </div>

            <div className="grid sm:grid-cols-2 gap-4">
              <button
                type="button"
                onClick={() => onUpdateSettings({ pinTopShelf: !settings.pinTopShelf })}
                className="flex items-center justify-between rounded-2xl bg-white/10 hover:bg-white/15 p-4 text-left transition cursor-pointer"
              >
                <div>
                  <div className="text-sm font-semibold text-white">Pin Apple TV Top Shelf</div>
                  <div className="text-xs text-white/60 mt-0.5">
                    Keep Smoke & Buccaneers visible on all dock tiles
                  </div>
                </div>
                <span
                  className={`w-6 h-6 rounded-full flex items-center justify-center ${
                    settings.pinTopShelf ? 'bg-sky-500 text-white' : 'bg-white/15 text-transparent'
                  }`}
                >
                  <Check className="w-3.5 h-3.5" />
                </span>
              </button>

              <button
                type="button"
                onClick={() => onUpdateSettings({ showRemoteHints: !settings.showRemoteHints })}
                className="flex items-center justify-between rounded-2xl bg-white/10 hover:bg-white/15 p-4 text-left transition cursor-pointer"
              >
                <div>
                  <div className="text-sm font-semibold text-white">Remote Navigation Hints</div>
                  <div className="text-xs text-white/60 mt-0.5">
                    Show subtle D-Pad keyboard guide at bottom
                  </div>
                </div>
                <span
                  className={`w-6 h-6 rounded-full flex items-center justify-center ${
                    settings.showRemoteHints ? 'bg-sky-500 text-white' : 'bg-white/15 text-transparent'
                  }`}
                >
                  <Check className="w-3.5 h-3.5" />
                </span>
              </button>
            </div>

            <div className="flex items-center justify-end gap-3">
              {isAndroidTv && (
                <button
                  type="button"
                  onClick={onOpenAndroidSettings}
                  className="rounded-full bg-white/15 hover:bg-white/25 text-white px-5 py-2.5 text-sm font-semibold transition cursor-pointer"
                >
                  Android TV Settings
                </button>
              )}
              <button
                type="button"
                onClick={onClose}
                className="rounded-full bg-white text-slate-950 px-6 py-2.5 text-sm font-bold hover:scale-105 transition cursor-pointer"
              >
                Done
              </button>
            </div>
          </div>
        ) : (
          selectedApp && (
            <div className="p-8 md:p-10 bg-black/45 flex flex-col items-center text-center">
              <div className="w-36 aspect-[16/10] rounded-2xl overflow-hidden ring-2 ring-white/30 shadow-2xl">
                <AppIconTile
                  appId={selectedApp.id}
                  iconBase64={selectedApp.iconBase64}
                  appName={selectedApp.name}
                />
              </div>
              <h2 className="text-2xl font-bold text-white mt-5">{selectedApp.name}</h2>
              <p className="text-sm text-white/70 mt-1.5 max-w-md">
                {isAndroidTv
                  ? `${selectedApp.name} is not installed on this Android TV box yet. Install it from Play Store or pin an installed app from All Apps.`
                  : `${selectedApp.category} • Ready to launch on your TV OS environment.`}
              </p>
              <div className="mt-6 flex items-center gap-3">
                {isAndroidTv && selectedApp.id !== 'playstore' && (
                  <button
                    type="button"
                    onClick={onOpenPlayStore}
                    className="flex items-center gap-2 rounded-full bg-white text-slate-950 px-6 py-2.5 text-sm font-bold hover:scale-105 transition cursor-pointer"
                  >
                    Open Play Store
                  </button>
                )}
                <button
                  type="button"
                  onClick={onClose}
                  className={`flex items-center gap-2 rounded-full px-6 py-2.5 text-sm font-bold hover:scale-105 transition cursor-pointer ${
                    isAndroidTv && selectedApp.id !== 'playstore'
                      ? 'bg-white/15 text-white'
                      : 'bg-white text-slate-950'
                  }`}
                >
                  <Tv className="w-4 h-4" />
                  {isAndroidTv ? 'Close' : `Launch ${selectedApp.name}`}
                </button>
              </div>
            </div>
          )
        )}
      </div>
    </div>
  );
};
