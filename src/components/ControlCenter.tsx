import React from 'react';
import {
  BellOff,
  Bluetooth,
  Layers,
  LayoutGrid,
  Monitor,
  Moon,
  Sparkles,
  Sun,
  Volume2,
  VolumeX,
  Wifi,
  X,
} from 'lucide-react';
import {
  DockLayout,
  GlassStyle,
  LauncherSettings,
  ResolutionMode,
  UserProfile,
} from '../types/launcher';
import { TvViewportMetrics } from '../hooks/useTvResolution';
import { USER_PROFILES } from '../data/apps';

interface ControlCenterProps {
  isOpen: boolean;
  settings: LauncherSettings;
  tvMetrics: TvViewportMetrics;
  isAndroidTv: boolean;
  ramCleanNote: string | null;
  onClose: () => void;
  onUpdateSettings: (patch: Partial<LauncherSettings>) => void;
  onTriggerScreensaver: () => void;
  onCleanMemory: () => void;
  onOpenAndroidSettings: (section: 'wifi' | 'bluetooth' | 'display' | 'all') => void;
}

export const ControlCenter: React.FC<ControlCenterProps> = ({
  isOpen,
  settings,
  tvMetrics,
  isAndroidTv,
  ramCleanNote,
  onClose,
  onUpdateSettings,
  onTriggerScreensaver,
  onCleanMemory,
  onOpenAndroidSettings,
}) => {
  if (!isOpen) return null;

  const glassStyles: { id: GlassStyle; label: string }[] = [
    { id: 'liquid', label: 'Liquid Glass' },
    { id: 'frosted', label: 'Frosted' },
    { id: 'oled', label: 'OLED Dark' },
  ];

  const dockLayouts: { id: DockLayout; label: string }[] = [
    { id: 'standard6', label: '6-Tile Dock' },
    { id: 'compact9', label: '9-Tile Grid' },
  ];

  const sleepOptions: { val: number | null; label: string }[] = [
    { val: null, label: 'Off' },
    { val: 30, label: '30m' },
    { val: 60, label: '1h' },
    { val: 120, label: '2h' },
  ];

  const resolutionModes: { id: ResolutionMode; label: string }[] = [
    { id: 'auto', label: 'Auto' },
    { id: '720p', label: '720p' },
    { id: '1080p', label: '1080p' },
    { id: '4k', label: '4K' },
  ];

  const overscanOptions: (0 | 2 | 4)[] = [0, 2, 4];

  const glassClass =
    settings.glassStyle === 'liquid'
      ? 'glass-liquid'
      : settings.glassStyle === 'frosted'
        ? 'glass-frosted'
        : 'glass-oled';

  return (
    <div
      className="fixed inset-0 z-50 flex justify-end bg-black/45 backdrop-blur-sm"
      onClick={onClose}
    >
      <aside
        data-tv-overlay="control-center"
        onClick={(e) => e.stopPropagation()}
        className={`${glassClass} m-4 md:m-6 w-full max-w-[380px] rounded-[32px] p-5 md:p-6 flex flex-col gap-5 overflow-y-auto no-scrollbar`}
      >
        {/* Header */}
        <div className="flex items-center justify-between">
          <div>
            <h2 className="text-lg font-bold tracking-tight text-white">Control Center</h2>
            <p className="text-[11px] text-white/55">tvOS Quick Settings & Profiles</p>
          </div>
          <button
            type="button"
            onClick={onClose}
            className="w-8 h-8 rounded-full bg-white/15 hover:bg-white/25 flex items-center justify-center text-white transition cursor-pointer"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* User Profiles */}
        <div className="rounded-2xl bg-black/25 border border-white/10 p-3">
          <div className="text-[11px] font-semibold uppercase tracking-wider text-white/50 mb-2.5">
            Active Profile
          </div>
          <div className="grid grid-cols-3 gap-2">
            {USER_PROFILES.map((profile: UserProfile) => {
              const active = settings.activeProfileId === profile.id;
              return (
                <button
                  key={profile.id}
                  type="button"
                  onClick={() => onUpdateSettings({ activeProfileId: profile.id })}
                  className={`flex flex-col items-center gap-1 rounded-xl py-2.5 px-2 text-xs font-medium transition cursor-pointer ${
                    active
                      ? 'bg-white text-slate-900 shadow-md'
                      : 'bg-white/10 text-white/80 hover:bg-white/15'
                  }`}
                >
                  <span className="text-lg">{profile.avatarEmoji}</span>
                  <span className="truncate max-w-full text-[11px]">{profile.name}</span>
                </button>
              );
            })}
          </div>
        </div>

        {/* Quick Connectivity & Audio Circles/Pills */}
        <div className="grid grid-cols-4 gap-2.5">
          <button
            type="button"
            onClick={() => onUpdateSettings({ wifiConnected: !settings.wifiConnected })}
            className={`flex flex-col items-center justify-center gap-1.5 rounded-2xl py-3 transition cursor-pointer ${
              settings.wifiConnected
                ? 'bg-sky-500 text-white shadow-[0_8px_20px_rgba(14,165,233,0.4)]'
                : 'bg-white/10 text-white/60 hover:bg-white/15'
            }`}
          >
            <Wifi className="w-5 h-5" />
            <span className="text-[10px] font-semibold">Wi-Fi</span>
          </button>

          <button
            type="button"
            onClick={() => onUpdateSettings({ bluetoothConnected: !settings.bluetoothConnected })}
            className={`flex flex-col items-center justify-center gap-1.5 rounded-2xl py-3 transition cursor-pointer ${
              settings.bluetoothConnected
                ? 'bg-blue-600 text-white shadow-[0_8px_20px_rgba(37,99,235,0.4)]'
                : 'bg-white/10 text-white/60 hover:bg-white/15'
            }`}
          >
            <Bluetooth className="w-5 h-5" />
            <span className="text-[10px] font-semibold">Audio</span>
          </button>

          <button
            type="button"
            onClick={() => onUpdateSettings({ doNotDisturb: !settings.doNotDisturb })}
            className={`flex flex-col items-center justify-center gap-1.5 rounded-2xl py-3 transition cursor-pointer ${
              settings.doNotDisturb
                ? 'bg-indigo-500 text-white shadow-[0_8px_20px_rgba(99,102,241,0.4)]'
                : 'bg-white/10 text-white/60 hover:bg-white/15'
            }`}
          >
            <BellOff className="w-5 h-5" />
            <span className="text-[10px] font-semibold">DND</span>
          </button>

          <button
            type="button"
            onClick={() => onUpdateSettings({ soundEnabled: !settings.soundEnabled })}
            className={`flex flex-col items-center justify-center gap-1.5 rounded-2xl py-3 transition cursor-pointer ${
              settings.soundEnabled
                ? 'bg-emerald-500 text-white shadow-[0_8px_20px_rgba(16,185,129,0.4)]'
                : 'bg-white/10 text-white/60 hover:bg-white/15'
            }`}
          >
            {settings.soundEnabled ? <Volume2 className="w-5 h-5" /> : <VolumeX className="w-5 h-5" />}
            <span className="text-[10px] font-semibold">UI Tick</span>
          </button>
        </div>

        {/* Display Brightness & Volume Sliders */}
        <div className="space-y-3 rounded-2xl bg-black/25 border border-white/10 p-3.5">
          <div className="flex items-center gap-3">
            <Sun className="w-4 h-4 text-amber-300 shrink-0" />
            <input
              type="range"
              min={35}
              max={100}
              value={settings.brightness}
              onChange={(e) => onUpdateSettings({ brightness: Number(e.target.value) })}
              className="w-full accent-white cursor-pointer"
              aria-label="Display Brightness"
            />
            <span className="text-[11px] font-medium text-white/75 w-8 text-right tabular-nums">
              {settings.brightness}%
            </span>
          </div>

          <div className="flex items-center gap-3">
            <Volume2 className="w-4 h-4 text-sky-300 shrink-0" />
            <input
              type="range"
              min={0}
              max={100}
              value={settings.volume}
              onChange={(e) => onUpdateSettings({ volume: Number(e.target.value) })}
              className="w-full accent-white cursor-pointer"
              aria-label="TV Volume"
            />
            <span className="text-[11px] font-medium text-white/75 w-8 text-right tabular-nums">
              {settings.volume}%
            </span>
          </div>
        </div>

        {/* Glass Theme & Dock Layout */}
        <div className="space-y-3 rounded-2xl bg-black/25 border border-white/10 p-3.5">
          <div className="flex items-center gap-1.5 text-[11px] font-semibold uppercase tracking-wider text-white/55">
            <Layers className="w-3.5 h-3.5" />
            <span>Glass Appearance</span>
          </div>
          <div className="grid grid-cols-3 gap-2">
            {glassStyles.map((item) => (
              <button
                key={item.id}
                type="button"
                onClick={() => onUpdateSettings({ glassStyle: item.id })}
                className={`rounded-xl py-2 px-2 text-[11px] font-semibold transition cursor-pointer ${
                  settings.glassStyle === item.id
                    ? 'bg-white text-slate-900'
                    : 'bg-white/10 text-white/75 hover:bg-white/15'
                }`}
              >
                {item.label}
              </button>
            ))}
          </div>

          <div className="flex items-center gap-1.5 text-[11px] font-semibold uppercase tracking-wider text-white/55 pt-1">
            <LayoutGrid className="w-3.5 h-3.5" />
            <span>Dock Configuration</span>
          </div>
          <div className="grid grid-cols-2 gap-2">
            {dockLayouts.map((item) => (
              <button
                key={item.id}
                type="button"
                onClick={() => onUpdateSettings({ dockLayout: item.id })}
                className={`rounded-xl py-2 px-2 text-[11px] font-semibold transition cursor-pointer ${
                  settings.dockLayout === item.id
                    ? 'bg-white text-slate-900'
                    : 'bg-white/10 text-white/75 hover:bg-white/15'
                }`}
              >
                {item.label}
              </button>
            ))}
          </div>
        </div>

        {/* TV Display Auto-Resolution & Overscan */}
        <div className="space-y-3 rounded-2xl bg-black/25 border border-white/10 p-3.5">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-1.5 text-[11px] font-semibold uppercase tracking-wider text-white/55">
              <Monitor className="w-3.5 h-3.5 text-sky-300" />
              <span>TV Display Scaling</span>
            </div>
            <span className="text-[11px] font-semibold text-sky-300 tabular-nums">
              {tvMetrics.resolutionTag} • {tvMetrics.refreshRate}Hz
            </span>
          </div>

          <div className="text-[11px] text-white/55 flex items-center justify-between">
            <span>
              Panel: {tvMetrics.physicalWidth}×{tvMetrics.physicalHeight}
            </span>
            <span>Scale: {(tvMetrics.scaleFactor * 100).toFixed(0)}%</span>
          </div>

          <div className="grid grid-cols-4 gap-1.5">
            {resolutionModes.map((mode) => (
              <button
                key={mode.id}
                type="button"
                onClick={() => onUpdateSettings({ resolutionMode: mode.id })}
                className={`rounded-xl py-1.5 text-[11px] font-semibold transition cursor-pointer ${
                  settings.resolutionMode === mode.id
                    ? 'bg-white text-slate-900'
                    : 'bg-white/10 text-white/75 hover:bg-white/15'
                }`}
              >
                {mode.label}
              </button>
            ))}
          </div>

          <div className="flex items-center justify-between pt-1">
            <span className="text-[11px] text-white/65 font-medium">TV Overscan Safe-Area</span>
            <div className="flex items-center gap-1.5">
              {overscanOptions.map((pct) => (
                <button
                  key={pct}
                  type="button"
                  onClick={() => onUpdateSettings({ overscanPercent: pct })}
                  className={`rounded-lg px-2.5 py-1 text-[11px] font-semibold transition cursor-pointer ${
                    settings.overscanPercent === pct
                      ? 'bg-sky-500 text-white'
                      : 'bg-white/10 text-white/75 hover:bg-white/15'
                  }`}
                >
                  {pct}%
                </button>
              ))}
            </div>
          </div>

          {isAndroidTv && (
            <button
              type="button"
              onClick={() => onOpenAndroidSettings('display')}
              className="w-full rounded-xl bg-white/10 hover:bg-white/15 py-2 text-[11px] font-semibold text-white transition cursor-pointer"
            >
              Open Android TV Display Settings
            </button>
          )}
        </div>

        {/* Sleep Timer & Utilities */}
        <div className="space-y-2.5">
          <div className="flex items-center justify-between text-[11px] font-semibold uppercase tracking-wider text-white/55 px-1">
            <span>Sleep Timer</span>
          </div>
          <div className="grid grid-cols-4 gap-2">
            {sleepOptions.map((opt) => (
              <button
                key={opt.label}
                type="button"
                onClick={() => onUpdateSettings({ sleepTimerMinutes: opt.val })}
                className={`rounded-xl py-1.5 text-xs font-semibold transition cursor-pointer ${
                  settings.sleepTimerMinutes === opt.val
                    ? 'bg-amber-400 text-slate-950'
                    : 'bg-white/10 text-white/75 hover:bg-white/15'
                }`}
              >
                {opt.label}
              </button>
            ))}
          </div>
        </div>

        <div className="grid grid-cols-2 gap-2.5 pt-1">
          <button
            type="button"
            onClick={onCleanMemory}
            className="flex items-center justify-center gap-2 rounded-2xl bg-white/12 hover:bg-white/20 py-3 px-3 text-xs font-semibold text-white transition cursor-pointer"
          >
            <Sparkles className="w-4 h-4 text-violet-300" />
            <span>{ramCleanNote ?? 'Clean TV'}</span>
          </button>

          <button
            type="button"
            onClick={() => {
              onClose();
              onTriggerScreensaver();
            }}
            className="flex items-center justify-center gap-2 rounded-2xl bg-white/12 hover:bg-white/20 py-3 px-3 text-xs font-semibold text-white transition cursor-pointer"
          >
            <Moon className="w-4 h-4 text-sky-300" />
            <span>Standby</span>
          </button>
        </div>
      </aside>
    </div>
  );
};
