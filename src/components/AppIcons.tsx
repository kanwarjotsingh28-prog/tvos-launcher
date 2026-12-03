import React from 'react';

interface AppIconProps {
  appId: string;
  iconBase64?: string;
  appName?: string;
  className?: string;
}

export const AppIconTile: React.FC<AppIconProps> = ({
  appId,
  iconBase64,
  appName,
  className = 'w-full h-full',
}) => {
  if (iconBase64) {
    return (
      <div
        className={`${className} flex items-center justify-center bg-gradient-to-b from-[#1d212c] to-[#0f1218]`}
      >
        <img
          src={iconBase64}
          alt={appName ?? appId}
          className="w-full h-full object-cover"
          draggable={false}
        />
      </div>
    );
  }

  switch (appId) {
    case 'fastway':
      return (
        <div
          className={`${className} flex flex-col items-center justify-center bg-gradient-to-br from-[#ea580c] via-[#c2410c] to-[#1e1b4b]`}
        >
          <span className="text-white font-black text-[15px] md:text-[18px] tracking-tight leading-none drop-shadow">
            FAST<span className="text-amber-300">WAY</span>
          </span>
          <span className="mt-1 px-2 py-0.5 rounded-full bg-white/20 text-[9px] font-bold tracking-widest uppercase text-white">
            IPTV LIVE
          </span>
        </div>
      );

    case 'youtube':
      return (
        <div
          className={`${className} flex items-center justify-center bg-gradient-to-b from-[#ffffff] to-[#e7ebf0]`}
        >
          <svg viewBox="0 0 120 84" className="w-[56%] h-[56%] drop-shadow-sm">
            <rect x="6" y="8" width="108" height="68" rx="18" fill="#FF0000" />
            <polygon points="49,26 49,58 78,42" fill="#FFFFFF" />
          </svg>
        </div>
      );

    case 'media':
      return (
        <div
          className={`${className} flex items-center justify-center bg-gradient-to-br from-[#1b2238] via-[#121626] to-[#0a0c14]`}
        >
          <svg viewBox="0 0 100 100" className="w-[54%] h-[54%]">
            <defs>
              <linearGradient id="mediaGrad1" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" stopColor="#38bdf8" />
                <stop offset="50%" stopColor="#6366f1" />
                <stop offset="100%" stopColor="#ec4899" />
              </linearGradient>
              <linearGradient id="mediaGrad2" x1="0%" y1="100%" x2="100%" y2="0%">
                <stop offset="0%" stopColor="#818cf8" />
                <stop offset="100%" stopColor="#22d3ee" />
              </linearGradient>
            </defs>
            <path
              d="M28 20 C24 18 20 21 20 26 L20 74 C20 79 24 82 28 80 L76 54 C81 51.5 81 48.5 76 46 Z"
              fill="url(#mediaGrad1)"
              opacity="0.95"
            />
            <path
              d="M34 32 L64 50 L34 68 Z"
              fill="url(#mediaGrad2)"
              opacity="0.7"
            />
            <polygon points="38,38 58,50 38,62" fill="#ffffff" opacity="0.95" />
          </svg>
        </div>
      );

    case 'appletv':
      return (
        <div
          className={`${className} flex items-center justify-center bg-gradient-to-b from-[#232428] via-[#121316] to-[#050507]`}
        >
          <div className="flex items-center gap-1.5 text-white">
            <svg viewBox="0 0 24 28" className="w-5 h-6 md:w-6 md:h-7 fill-current -mt-0.5">
              <path d="M18.71 19.5c-.83 1.24-1.71 2.45-3.05 2.47-1.34.03-1.77-.79-3.29-.79-1.53 0-2 .77-3.27.82-1.31.05-2.3-1.32-3.14-2.53C4.25 17 2.94 12.45 4.7 9.39c.87-1.52 2.43-2.48 4.12-2.51 1.28-.02 2.5.87 3.29.87.78 0 2.26-1.07 3.81-.91.65.03 2.47.26 3.64 1.98-.09.06-2.17 1.28-2.15 3.81.03 3.02 2.65 4.03 2.68 4.04-.03.07-.42 1.44-1.38 2.83M15.97 6.33c.64-.78 1.08-1.86.96-2.94-.93.04-2.06.62-2.72 1.4-.58.68-1.1 1.79-.96 2.84 1.04.08 2.08-.52 2.72-1.3" />
            </svg>
            <span className="text-[22px] md:text-[26px] font-semibold tracking-tight leading-none">
              tv
            </span>
          </div>
        </div>
      );

    case 'prime':
      return (
        <div
          className={`${className} flex flex-col items-center justify-center bg-gradient-to-b from-[#1790ff] via-[#0066cc] to-[#004494]`}
        >
          <span className="text-white font-bold text-[15px] md:text-[18px] tracking-tight leading-none">
            prime
          </span>
          <span className="text-white/95 font-medium text-[12px] md:text-[14px] tracking-wide leading-tight mt-0.5">
            video
          </span>
          <svg viewBox="0 0 80 18" className="w-[46%] mt-0.5">
            <path
              d="M8 4 Q40 16 70 4"
              fill="none"
              stroke="#38bdf8"
              strokeWidth="3.5"
              strokeLinecap="round"
            />
            <path
              d="M65 2 L73 4 L69 11"
              fill="none"
              stroke="#38bdf8"
              strokeWidth="3"
              strokeLinecap="round"
              strokeLinejoin="round"
            />
          </svg>
        </div>
      );

    case 'playstore':
      return (
        <div
          className={`${className} flex items-center justify-center bg-gradient-to-b from-[#ffffff] to-[#e9edf2]`}
        >
          <svg viewBox="0 0 100 100" className="w-[50%] h-[50%]">
            <path d="M18 14 C16 16 15 19 15 23 L15 77 C15 81 16 84 18 86 L53 50 Z" fill="#00D2FF" />
            <path d="M53 50 L68 35 L24 11 C21 9 19 11 18 14 Z" fill="#00E676" />
            <path d="M68 65 L53 50 L18 86 C19 89 21 91 24 89 Z" fill="#FF3D00" />
            <path d="M84 44 L68 35 L53 50 L68 65 L84 56 C89 53 89 47 84 44 Z" fill="#FFC400" />
          </svg>
        </div>
      );

    case 'settings':
      return (
        <div
          className={`${className} flex items-center justify-center bg-gradient-to-b from-[#8b939e] via-[#5d646e] to-[#393e46]`}
        >
          <svg viewBox="0 0 100 100" className="w-[64%] h-[64%] drop-shadow">
            <circle cx="50" cy="50" r="36" fill="#2a2e35" stroke="#cbd5e1" strokeWidth="3" />
            <circle
              cx="50"
              cy="50"
              r="26"
              fill="none"
              stroke="#94a3b8"
              strokeWidth="7"
              strokeDasharray="6 6"
            />
            <circle cx="50" cy="50" r="16" fill="#475569" stroke="#e2e8f0" strokeWidth="2.5" />
            <circle cx="50" cy="50" r="6" fill="#1e293b" />
          </svg>
        </div>
      );

    case 'netflix':
      return (
        <div className={`${className} flex items-center justify-center bg-gradient-to-b from-[#171717] to-[#080808]`}>
          <svg viewBox="0 0 64 80" className="w-[42%] h-[56%]">
            <rect x="12" y="8" width="12" height="64" fill="#b91c1c" />
            <rect x="40" y="8" width="12" height="64" fill="#b91c1c" />
            <polygon points="12,8 24,8 52,72 40,72" fill="#ef4444" />
          </svg>
        </div>
      );

    case 'disney':
      return (
        <div
          className={`${className} flex items-center justify-center bg-gradient-to-b from-[#0b1f54] via-[#071640] to-[#040c24]`}
        >
          <div className="flex flex-col items-center">
            <svg viewBox="0 0 90 36" className="w-[70%]">
              <path
                d="M12 28 Q45 4 76 22"
                fill="none"
                stroke="#38bdf8"
                strokeWidth="2.5"
                strokeLinecap="round"
              />
            </svg>
            <span className="text-white font-bold text-[15px] md:text-[18px] tracking-tight -mt-2">
              Disney<span className="text-[#38bdf8]">+</span>
            </span>
          </div>
        </div>
      );

    case 'spotify':
      return (
        <div className={`${className} flex items-center justify-center bg-gradient-to-b from-[#1ed760] to-[#129b43]`}>
          <svg viewBox="0 0 100 100" className="w-[54%] h-[54%]">
            <circle cx="50" cy="50" r="40" fill="#09090b" />
            <path d="M28 40 Q50 32 72 42" fill="none" stroke="#1ed760" strokeWidth="6" strokeLinecap="round" />
            <path d="M32 54 Q50 47 68 55" fill="none" stroke="#1ed760" strokeWidth="5.5" strokeLinecap="round" />
            <path d="M36 67 Q50 62 64 68" fill="none" stroke="#1ed760" strokeWidth="5" strokeLinecap="round" />
          </svg>
        </div>
      );

    case 'plex':
      return (
        <div className={`${className} flex items-center justify-center bg-gradient-to-b from-[#2a2723] to-[#141210]`}>
          <span className="text-2xl md:text-3xl font-extrabold tracking-tight text-white">
            pl<span className="text-[#e5a00d]">e</span>x
          </span>
        </div>
      );

    case 'twitch':
      return (
        <div className={`${className} flex items-center justify-center bg-gradient-to-b from-[#9146ff] to-[#6425c9]`}>
          <svg viewBox="0 0 80 80" className="w-[48%] h-[48%]">
            <polygon points="18,12 68,12 68,48 52,64 38,64 28,72 28,64 18,64" fill="#ffffff" />
            <rect x="34" y="25" width="7" height="19" fill="#9146ff" />
            <rect x="50" y="25" width="7" height="19" fill="#9146ff" />
          </svg>
        </div>
      );

    case 'crunchyroll':
      return (
        <div className={`${className} flex items-center justify-center bg-gradient-to-b from-[#ff7b1c] to-[#d9480f]`}>
          <svg viewBox="0 0 100 100" className="w-[52%] h-[52%]">
            <circle cx="50" cy="50" r="32" fill="#ffffff" />
            <circle cx="56" cy="50" r="21" fill="#f97316" />
            <circle cx="62" cy="48" r="10" fill="#ffffff" />
          </svg>
        </div>
      );

    case 'kodi':
      return (
        <div className={`${className} flex items-center justify-center bg-gradient-to-b from-[#17a2d6] to-[#0d628c]`}>
          <div className="w-[46%] h-[46%] rotate-45 rounded-lg border-4 border-white/90 flex items-center justify-center bg-white/15">
            <span className="-rotate-45 text-white font-black text-base md:text-lg">K</span>
          </div>
        </div>
      );

    case 'steam':
      return (
        <div className={`${className} flex items-center justify-center bg-gradient-to-b from-[#1b2838] to-[#0e1621]`}>
          <svg viewBox="0 0 100 100" className="w-[56%] h-[56%]">
            <circle cx="50" cy="50" r="36" fill="none" stroke="#66c0f4" strokeWidth="6" />
            <circle cx="62" cy="38" r="12" fill="#66c0f4" />
            <circle cx="38" cy="62" r="9" fill="#ffffff" />
            <line x1="38" y1="62" x2="62" y2="38" stroke="#66c0f4" strokeWidth="8" strokeLinecap="round" />
          </svg>
        </div>
      );

    case 'files':
      return (
        <div className={`${className} flex items-center justify-center bg-gradient-to-b from-[#f8fafc] to-[#dbeafe]`}>
          <svg viewBox="0 0 100 80" className="w-[54%] h-[54%]">
            <path d="M12 16 H38 L46 25 H88 V68 H12 Z" fill="#38bdf8" rx="6" />
            <rect x="12" y="28" width="76" height="40" rx="6" fill="#0284c7" />
          </svg>
        </div>
      );

    default:
      return (
        <div className={`${className} flex items-center justify-center bg-gradient-to-b from-[#6366f1] to-[#312e81]`}>
          <svg viewBox="0 0 100 100" className="w-[52%] h-[52%]">
            <circle cx="50" cy="50" r="34" fill="none" stroke="#ffffff" strokeWidth="5" />
            <ellipse cx="50" cy="50" rx="16" ry="34" fill="none" stroke="#ffffff" strokeWidth="4" />
            <line x1="16" y1="50" x2="84" y2="50" stroke="#ffffff" strokeWidth="4" />
          </svg>
        </div>
      );
  }
};
