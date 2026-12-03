import React from 'react';
import { HeroItem } from '../types/launcher';

interface HeroArtworkProps {
  item: HeroItem;
}

export const HeroArtwork: React.FC<HeroArtworkProps> = ({ item }) => {
  const renderScene = () => {
    switch (item.artVariant) {
      case 'smoke':
        return (
          <div className="relative w-full h-full overflow-hidden bg-gradient-to-br from-[#2d332c] via-[#1c1d18] to-[#0f100d]">
            {/* Warm atmospheric smoke & ember glow */}
            <div className="absolute -right-8 -top-10 w-72 h-72 rounded-full bg-amber-500/25 blur-3xl" />
            <div className="absolute left-1/3 bottom-0 w-64 h-64 rounded-full bg-emerald-900/35 blur-3xl" />
            {/* Dramatic dual silhouettes mimicking Smoke poster */}
            <svg viewBox="0 0 600 340" className="absolute inset-0 w-full h-full opacity-90" preserveAspectRatio="xMidYMid slice">
              <defs>
                <radialGradient id="smokeLight" cx="68%" cy="38%" r="55%">
                  <stop offset="0%" stopColor="#f59e0b" stopOpacity="0.45" />
                  <stop offset="60%" stopColor="#78350f" stopOpacity="0.18" />
                  <stop offset="100%" stopColor="#090a09" stopOpacity="0" />
                </radialGradient>
              </defs>
              <rect width="600" height="340" fill="url(#smokeLight)" />
              {/* Smoke plumes */}
              <path d="M0,260 Q140,180 260,240 T560,160 L600,340 L0,340 Z" fill="#181815" opacity="0.55" />
              {/* Character silhouettes */}
              <ellipse cx="445" cy="145" rx="46" ry="56" fill="#c28e5c" opacity="0.28" />
              <path d="M365,340 C365,245 395,195 445,195 C495,195 525,245 535,340 Z" fill="#1b1916" />
              <ellipse cx="325" cy="182" rx="38" ry="46" fill="#d6a575" opacity="0.32" />
              <path d="M245,340 C252,255 280,222 325,222 C370,222 396,260 405,340 Z" fill="#111210" />
            </svg>
            {/* Title treatment matching reel */}
            <div className="absolute left-7 top-1/2 -translate-y-1/2 z-10">
              <div className="text-[36px] md:text-[44px] font-extrabold tracking-[0.14em] text-[#e7e2d8] drop-shadow-[0_4px_20px_rgba(0,0,0,0.85)] leading-none">
                SMOKE
              </div>
            </div>
          </div>
        );

      case 'buccaneers':
        return (
          <div className="relative w-full h-full overflow-hidden bg-gradient-to-br from-[#d9b8d4] via-[#8c6b8f] to-[#2e1e36]">
            <div className="absolute left-10 top-6 w-64 h-64 rounded-full bg-pink-200/35 blur-3xl" />
            <div className="absolute right-8 bottom-0 w-72 h-72 rounded-full bg-violet-950/50 blur-3xl" />
            <svg viewBox="0 0 600 340" className="absolute inset-0 w-full h-full" preserveAspectRatio="xMidYMid slice">
              <defs>
                <linearGradient id="bucSky" x1="0" y1="0" x2="1" y2="1">
                  <stop offset="0%" stopColor="#f3d5e8" stopOpacity="0.85" />
                  <stop offset="55%" stopColor="#b08cb8" stopOpacity="0.55" />
                  <stop offset="100%" stopColor="#261730" stopOpacity="0.9" />
                </linearGradient>
              </defs>
              <rect width="600" height="340" fill="url(#bucSky)" />
              {/* Three editorial silhouettes */}
              <ellipse cx="195" cy="140" rx="34" ry="42" fill="#2b1725" opacity="0.72" />
              <path d="M120,340 C128,240 155,190 195,190 C235,190 258,240 265,340 Z" fill="#32192b" opacity="0.82" />
              <ellipse cx="425" cy="136" rx="34" ry="42" fill="#231222" opacity="0.78" />
              <path d="M350,340 C358,238 388,188 425,188 C462,188 488,238 498,340 Z" fill="#1e1022" opacity="0.88" />
              <ellipse cx="310" cy="150" rx="36" ry="45" fill="#4a1c31" opacity="0.85" />
              <path d="M228,340 C236,232 268,196 310,196 C352,196 384,232 394,340 Z" fill="#6b1d3d" opacity="0.9" />
            </svg>
            {/* Stylized cyan/gold title matching reel */}
            <div className="absolute inset-x-0 bottom-11 text-center z-10 px-6">
              <div className="text-[28px] md:text-[34px] font-black tracking-[0.06em] uppercase text-[#67e8f9] drop-shadow-[0_4px_16px_rgba(0,0,0,0.85)]">
                THE BUCCANEERS
              </div>
            </div>
          </div>
        );

      case 'severance':
        return (
          <div className="relative w-full h-full overflow-hidden bg-gradient-to-br from-[#0e3a42] via-[#0b232a] to-[#050d12]">
            <div className="absolute inset-0 bg-[radial-gradient(circle_at_60%_35%,rgba(45,212,191,0.28),transparent_55%)]" />
            <svg viewBox="0 0 600 340" className="absolute inset-0 w-full h-full opacity-55">
              <rect x="60" y="30" width="480" height="240" fill="none" stroke="#5eead4" strokeWidth="1" opacity="0.25" />
              <line x1="300" y1="0" x2="300" y2="340" stroke="#5eead4" strokeWidth="1" opacity="0.2" />
              <circle cx="300" cy="155" r="78" fill="#0f766e" opacity="0.28" />
            </svg>
            <div className="absolute left-7 top-1/2 -translate-y-1/2 z-10">
              <div className="text-[32px] md:text-[38px] font-light tracking-[0.26em] uppercase text-teal-100 drop-shadow-lg">
                SEVERANCE
              </div>
            </div>
          </div>
        );

      case 'silo':
        return (
          <div className="relative w-full h-full overflow-hidden bg-gradient-to-br from-[#3b2f21] via-[#1c1917] to-[#0c0a09]">
            <div className="absolute right-12 top-8 w-64 h-64 rounded-full bg-amber-500/20 blur-3xl" />
            <svg viewBox="0 0 600 340" className="absolute inset-0 w-full h-full opacity-45">
              <circle cx="360" cy="170" r="140" fill="none" stroke="#f59e0b" strokeWidth="2" opacity="0.35" />
              <circle cx="360" cy="170" r="100" fill="none" stroke="#f59e0b" strokeWidth="1.5" opacity="0.25" />
              <circle cx="360" cy="170" r="60" fill="none" stroke="#fbbf24" strokeWidth="1" opacity="0.25" />
            </svg>
            <div className="absolute left-8 top-1/2 -translate-y-1/2 z-10">
              <div className="text-[40px] md:text-[48px] font-black tracking-[0.22em] text-amber-100/95">
                SILO
              </div>
            </div>
          </div>
        );

      default:
        return (
          <div
            className="relative w-full h-full overflow-hidden"
            style={{
              background: `linear-gradient(135deg, ${item.accentColor}44 0%, ${item.secondaryColor} 55%, #090b10 100%)`,
            }}
          >
            <div
              className="absolute -right-12 -top-12 w-72 h-72 rounded-full blur-3xl opacity-45"
              style={{ backgroundColor: item.accentColor }}
            />
            <div
              className="absolute left-12 bottom-0 w-56 h-56 rounded-full blur-3xl opacity-25"
              style={{ backgroundColor: item.accentColor }}
            />
            <div className="absolute inset-0 bg-[radial-gradient(circle_at_75%_30%,rgba(255,255,255,0.12),transparent_55%)]" />
            <div className="absolute left-7 top-1/2 -translate-y-1/2 pr-8 z-10">
              <div className="text-[26px] md:text-[32px] font-bold tracking-tight text-white/95 drop-shadow-md leading-tight">
                {item.title}
              </div>
              {item.genre && (
                <div className="mt-1.5 text-xs font-medium uppercase tracking-widest text-white/60">
                  {item.genre}
                </div>
              )}
            </div>
          </div>
        );
    }
  };

  return (
    <div className="relative w-full h-full overflow-hidden">
      {renderScene()}
      {/* Top-right badge matching tv watermark in reel */}
      {item.badge && (
        <div className="absolute top-3.5 right-4 z-20 px-2.5 py-0.5 rounded-full bg-black/35 backdrop-blur-md border border-white/15 text-[11px] font-semibold tracking-wide text-white/95">
          {item.badge}
        </div>
      )}
      {/* Bottom gradient scrim + bottom-left crisp title & subtitle */}
      <div className="absolute inset-x-0 bottom-0 h-28 bg-gradient-to-t from-black/85 via-black/45 to-transparent z-10 pointer-events-none" />
      <div className="absolute left-5 bottom-4 right-5 z-20 flex items-end justify-between gap-4">
        <div>
          <h3 className="text-[15px] md:text-[17px] font-semibold text-white tracking-tight leading-snug drop-shadow">
            {item.title}
          </h3>
          <p className="text-[11px] md:text-xs text-white/70 font-medium mt-0.5">{item.subtitle}</p>
        </div>
        {item.year && (
          <span className="text-[11px] text-white/60 font-medium shrink-0">
            {item.year} • {item.rating ?? '4K'}
          </span>
        )}
      </div>
    </div>
  );
};
