import React, { useEffect, useState } from 'react';
import { BellOff, Bluetooth, Wifi, WifiOff } from 'lucide-react';
import { LauncherSettings, UserProfile } from '../types/launcher';

interface TopBarProps {
  settings: LauncherSettings;
  activeProfile: UserProfile;
  isFocused: boolean;
  onOpenControlCenter: () => void;
  onFocusTopBar: () => void;
}

export const TopBar: React.FC<TopBarProps> = ({
  settings,
  activeProfile,
  isFocused,
  onOpenControlCenter,
  onFocusTopBar,
}) => {
  const [now, setNow] = useState(() => new Date());

  useEffect(() => {
    const timer = window.setInterval(() => setNow(new Date()), 10000);
    return () => window.clearInterval(timer);
  }, []);

  const formattedTime = now
    .toLocaleTimeString([], { hour: 'numeric', minute: '2-digit', hour12: true })
    .toLowerCase();

  return (
    <header className="relative z-30 flex items-center justify-between px-8 md:px-14 pt-6 md:pt-8">
      {/* Subtle active profile / status indicator on the left when in Kids or custom mode */}
      <div className="flex items-center gap-2.5">
        {activeProfile.id !== 'default' && (
          <div className="pill-glass flex items-center gap-2 rounded-full px-3.5 py-1.5 text-xs font-medium text-white/90">
            <span>{activeProfile.avatarEmoji}</span>
            <span>{activeProfile.name}</span>
          </div>
        )}
        {settings.sleepTimerMinutes && (
          <div className="pill-glass rounded-full px-3 py-1.5 text-[11px] font-medium text-amber-200/90">
            Sleep in {settings.sleepTimerMinutes}m
          </div>
        )}
      </div>

      {/* Exact match to the top-right frosted clock + blue Control Center button pill */}
      <button
        type="button"
        onClick={onOpenControlCenter}
        onMouseEnter={onFocusTopBar}
        aria-label="Open Control Center"
        className={`pill-glass group flex items-center gap-3 rounded-full pl-4 pr-1.5 py-1.5 transition-all duration-300 ease-out cursor-pointer outline-none ${
          isFocused
            ? 'scale-105 ring-2 ring-white/80 shadow-[0_12px_36px_rgba(255,255,255,0.22)]'
            : 'hover:scale-[1.03]'
        }`}
      >
        <div className="flex items-center gap-2 text-white/75">
          {!settings.wifiConnected && <WifiOff className="w-3.5 h-3.5 text-rose-300" />}
          {settings.wifiConnected && settings.doNotDisturb && (
            <BellOff className="w-3.5 h-3.5 text-amber-300" />
          )}
          {settings.bluetoothConnected && settings.wifiConnected && !settings.doNotDisturb && (
            <Bluetooth className="w-3 h-3 text-sky-300/80 hidden sm:block" />
          )}
          {settings.wifiConnected && !settings.bluetoothConnected && !settings.doNotDisturb && (
            <Wifi className="w-3 h-3 text-white/60 hidden sm:block" />
          )}
        </div>

        <span className="text-[14px] md:text-[15px] font-semibold tracking-tight text-white tabular-nums">
          {formattedTime}
        </span>

        {/* Blue circular Control Center emblem matching the reel */}
        <div className="relative w-7 h-7 md:w-8 md:h-8 rounded-full bg-gradient-to-b from-[#38bdf8] via-[#0284c7] to-[#0369a1] flex items-center justify-center shadow-inner border border-white/40">
          <svg viewBox="0 0 24 24" className="w-4 h-4 text-white" fill="none" stroke="currentColor" strokeWidth="2.2">
            <line x1="4" y1="8" x2="20" y2="8" strokeLinecap="round" />
            <circle cx="9" cy="8" r="2" fill="currentColor" />
            <line x1="4" y1="16" x2="20" y2="16" strokeLinecap="round" />
            <circle cx="15" cy="16" r="2" fill="currentColor" />
          </svg>
        </div>
      </button>
    </header>
  );
};
