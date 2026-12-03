import React, { useEffect, useState } from 'react';

interface ScreensaverProps {
  isActive: boolean;
  onWake: () => void;
}

export const Screensaver: React.FC<ScreensaverProps> = ({ isActive, onWake }) => {
  const [time, setTime] = useState(() => new Date());

  useEffect(() => {
    if (!isActive) return;
    const t = window.setInterval(() => setTime(new Date()), 5000);
    return () => window.clearInterval(t);
  }, [isActive]);

  if (!isActive) return null;

  return (
    <div
      onClick={onWake}
      className="fixed inset-0 z-[60] bg-[#04060b] overflow-hidden cursor-pointer flex items-end justify-between p-12"
    >
      {/* Aerial-style drifting atmospheric auroras */}
      <div className="animate-aerial absolute inset-0 pointer-events-none">
        <div className="absolute top-[-10%] left-[10%] w-[55vw] h-[55vw] rounded-full bg-sky-500/20 blur-[120px]" />
        <div className="absolute bottom-[-15%] right-[5%] w-[60vw] h-[60vw] rounded-full bg-violet-600/20 blur-[140px]" />
        <div className="absolute top-[25%] right-[25%] w-[35vw] h-[35vw] rounded-full bg-amber-500/15 blur-[110px]" />
      </div>

      <div className="relative z-10 text-white/50 text-xs font-medium tracking-wider uppercase">
        Aerial Standby • Press any key or click to wake
      </div>

      <div className="relative z-10 text-right">
        <div className="text-5xl md:text-6xl font-light tracking-tight text-white/90 tabular-nums">
          {time.toLocaleTimeString([], { hour: 'numeric', minute: '2-digit', hour12: true })}
        </div>
        <div className="text-sm text-white/60 mt-1">
          {time.toLocaleDateString([], { weekday: 'long', month: 'long', day: 'numeric' })}
        </div>
      </div>
    </div>
  );
};
