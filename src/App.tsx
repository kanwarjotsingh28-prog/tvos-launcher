import React, { useCallback, useEffect, useMemo, useState } from 'react';
import {
  DEFAULT_COMPACT_DOCK_IDS,
  DEFAULT_STANDARD_DOCK_IDS,
  TV_APPS,
  USER_PROFILES,
} from './data/apps';
import { FocusZone, HeroItem, LauncherSettings, TvApp } from './types/launcher';
import { tvAudio } from './utils/sound';
import { handleOverlaySpatialNav } from './utils/spatialNav';
import { useTvResolution } from './hooks/useTvResolution';
import {
  cleanNativeMemory,
  getNativeInstalledApps,
  isRunningOnAndroidTv,
  launchNativeApp,
  openNativeSettings,
} from './bridge/androidBridge';
import { TopBar } from './components/TopBar';
import { TopShelf } from './components/TopShelf';
import { Dock } from './components/Dock';
import { AppGrid } from './components/AppGrid';
import { ControlCenter } from './components/ControlCenter';
import { AppLaunchModal } from './components/AppLaunchModal';
import { Screensaver } from './components/Screensaver';

const SETTINGS_STORAGE_KEY = 'tvos_launcher_settings_v1';
const DOCK_STORAGE_KEY = 'tvos_launcher_dock_v1';

const DEFAULT_SETTINGS: LauncherSettings = {
  glassStyle: 'liquid',
  dockLayout: 'standard6',
  soundEnabled: true,
  showRemoteHints: true,
  pinTopShelf: false,
  brightness: 100,
  volume: 65,
  wifiConnected: true,
  bluetoothConnected: true,
  doNotDisturb: false,
  sleepTimerMinutes: null,
  activeProfileId: 'default',
  overscanPercent: 0,
  resolutionMode: 'auto',
};

function loadInitialSettings(): LauncherSettings {
  try {
    const raw = localStorage.getItem(SETTINGS_STORAGE_KEY);
    if (!raw) return DEFAULT_SETTINGS;
    return { ...DEFAULT_SETTINGS, ...JSON.parse(raw) };
  } catch {
    return DEFAULT_SETTINGS;
  }
}

function loadInitialDockIds(): string[] {
  try {
    const raw = localStorage.getItem(DOCK_STORAGE_KEY);
    if (!raw) return DEFAULT_STANDARD_DOCK_IDS;
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) && parsed.length > 0 ? parsed : DEFAULT_STANDARD_DOCK_IDS;
  } catch {
    return DEFAULT_STANDARD_DOCK_IDS;
  }
}

export const App: React.FC = () => {
  const [settings, setSettings] = useState<LauncherSettings>(loadInitialSettings);
  const [customDockIds, setCustomDockIds] = useState<string[]>(loadInitialDockIds);

  const isAndroidTv = useMemo(() => isRunningOnAndroidTv(), []);
  const tvMetrics = useTvResolution(settings.resolutionMode);

  // Merge native installed Android TV apps (including Fastway IPTV) when running inside APK
  const allApps = useMemo<TvApp[]>(() => {
    const nativeApps = getNativeInstalledApps();
    if (!nativeApps || nativeApps.length === 0) return TV_APPS;

    const merged: TvApp[] = [...TV_APPS];
    for (const nativeApp of nativeApps) {
      const lowerPkg = nativeApp.packageName.toLowerCase();
      const lowerName = nativeApp.name.toLowerCase();

      // Match known curated entries so they keep bespoke Liquid Glass icons & Top Shelf cards
      const existing = merged.find((curated) => {
        if (curated.packageName && curated.packageName.toLowerCase() === lowerPkg) return true;
        if (curated.id === 'fastway' && (lowerPkg.includes('fastway') || lowerName.includes('fastway'))) {
          return true;
        }
        return curated.name.toLowerCase() === lowerName;
      });

      if (existing) {
        existing.packageName = nativeApp.packageName;
        if (nativeApp.iconBase64 && existing.id !== 'appletv' && existing.id !== 'youtube' && existing.id !== 'prime' && existing.id !== 'playstore' && existing.id !== 'settings') {
          existing.iconBase64 = nativeApp.iconBase64;
        }
      } else {
        merged.push({
          id: `pkg:${nativeApp.packageName}`,
          name: nativeApp.name,
          packageName: nativeApp.packageName,
          iconBase64: nativeApp.iconBase64,
          category: nativeApp.isFastway ? 'Live TV' : 'Streaming',
          accentColor: '#38bdf8',
          shelfTitle: `${nativeApp.name} on TV`,
          kidsAllowed: !nativeApp.isSystem,
          heroItems: TV_APPS[2].heroItems,
        });
      }
    }
    return merged;
  }, []);

  // Default focus on Apple TV (index 2) in the dock — matching the reel layout
  const [focusZone, setFocusZone] = useState<FocusZone>('dock');
  const [dockIndex, setDockIndex] = useState<number>(2);
  const [shelfIndex, setShelfIndex] = useState<number>(0);
  const [gridIndex, setGridIndex] = useState<number>(0);

  const [isAppGridOpen, setIsAppGridOpen] = useState(false);
  const [isControlCenterOpen, setIsControlCenterOpen] = useState(false);
  const [isScreensaverActive, setIsScreensaverActive] = useState(false);

  const [launchedHero, setLaunchedHero] = useState<HeroItem | null>(null);
  const [launchedApp, setLaunchedApp] = useState<TvApp | null>(null);
  const [ramCleanNote, setRamCleanNote] = useState<string | null>(null);

  useEffect(() => {
    try {
      localStorage.setItem(SETTINGS_STORAGE_KEY, JSON.stringify(settings));
    } catch {
      // ignore storage errors
    }
  }, [settings]);

  useEffect(() => {
    try {
      localStorage.setItem(DOCK_STORAGE_KEY, JSON.stringify(customDockIds));
    } catch {
      // ignore storage errors
    }
  }, [customDockIds]);

  const activeProfile = useMemo(
    () => USER_PROFILES.find((p) => p.id === settings.activeProfileId) ?? USER_PROFILES[0],
    [settings.activeProfileId]
  );

  const visibleApps = useMemo(() => {
    if (!activeProfile.isKids) return allApps;
    return allApps.filter((a) => a.kidsAllowed);
  }, [activeProfile.isKids, allApps]);

  const dockApps = useMemo(() => {
    const targetCount = settings.dockLayout === 'compact9' ? 9 : 6;
    const sourceIds =
      settings.dockLayout === 'compact9' && customDockIds.length < 9
        ? Array.from(new Set([...customDockIds, ...DEFAULT_COMPACT_DOCK_IDS]))
        : customDockIds;

    const resolved = sourceIds
      .map((id) => visibleApps.find((a) => a.id === id))
      .filter((a): a is TvApp => Boolean(a));

    if (resolved.length < targetCount) {
      for (const app of visibleApps) {
        if (!resolved.some((r) => r.id === app.id)) {
          resolved.push(app);
        }
        if (resolved.length >= targetCount) break;
      }
    }
    return resolved.slice(0, targetCount);
  }, [customDockIds, settings.dockLayout, visibleApps]);

  const safeDockIndex = Math.min(dockIndex, Math.max(0, dockApps.length - 1));
  const activeDockApp = dockApps[safeDockIndex] ?? visibleApps[0];

  const appleTvApp = useMemo(
    () => allApps.find((a) => a.id === 'appletv') ?? allApps[0],
    [allApps]
  );

  const shelfSourceApp = settings.pinTopShelf ? appleTvApp : activeDockApp;
  const shelfItems = shelfSourceApp?.heroItems ?? appleTvApp.heroItems;
  const safeShelfIndex = Math.min(shelfIndex, Math.max(0, shelfItems.length - 1));
  const activeHero = shelfItems[safeShelfIndex] ?? shelfItems[0];

  useEffect(() => {
    setShelfIndex(0);
  }, [activeDockApp?.id]);

  const updateSettings = useCallback((patch: Partial<LauncherSettings>) => {
    setSettings((prev) => ({ ...prev, ...patch }));
  }, []);

  const handleTogglePinToDock = useCallback((appId: string) => {
    setCustomDockIds((prev) => {
      if (prev.includes(appId)) {
        if (prev.length <= 3) return prev;
        return prev.filter((id) => id !== appId);
      }
      return [...prev, appId];
    });
  }, []);

  const handleCleanMemory = useCallback(() => {
    tvAudio.playSelect(settings.soundEnabled);
    const freed = cleanNativeMemory();
    setRamCleanNote(freed !== null ? `Freed ${freed} MB` : 'Freed 640 MB');
    window.setTimeout(() => setRamCleanNote(null), 2600);
  }, [settings.soundEnabled]);

  const handleLaunchApp = useCallback(
    (app: TvApp) => {
      tvAudio.playSelect(settings.soundEnabled);
      if (app.id !== 'settings' && isAndroidTv && app.packageName) {
        const ok = launchNativeApp(app.packageName);
        if (ok) return;
      }
      setLaunchedHero(null);
      setLaunchedApp(app);
    },
    [isAndroidTv, settings.soundEnabled]
  );

  const handleSelectHero = useCallback(
    (item: HeroItem) => {
      tvAudio.playSelect(settings.soundEnabled);
      setLaunchedApp(null);
      setLaunchedHero(item);
    },
    [settings.soundEnabled]
  );

  // Full D-Pad / TV Remote keyboard navigation
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (isScreensaverActive) {
        e.preventDefault();
        setIsScreensaverActive(false);
        tvAudio.playBack(settings.soundEnabled);
        return;
      }

      if (e.key === 'c' || e.key === 'C') {
        e.preventDefault();
        tvAudio.playSelect(settings.soundEnabled);
        setIsControlCenterOpen((prev) => !prev);
        return;
      }

      if (e.key === 'h' || e.key === 'H') {
        e.preventDefault();
        tvAudio.playBack(settings.soundEnabled);
        setLaunchedApp(null);
        setLaunchedHero(null);
        setIsControlCenterOpen(false);
        setIsAppGridOpen(false);
        setFocusZone('dock');
        return;
      }

      if (e.key === 'Escape' || e.key === 'Backspace') {
        e.preventDefault();
        tvAudio.playBack(settings.soundEnabled);
        if (launchedHero || launchedApp) {
          setLaunchedHero(null);
          setLaunchedApp(null);
          return;
        }
        if (isControlCenterOpen) {
          setIsControlCenterOpen(false);
          return;
        }
        if (isAppGridOpen) {
          setIsAppGridOpen(false);
          setFocusZone('dock');
          return;
        }
        setFocusZone('dock');
        return;
      }

      if (launchedHero || launchedApp) {
        if (handleOverlaySpatialNav('[data-tv-overlay="modal"]', e.key)) {
          e.preventDefault();
          tvAudio.playFocus(settings.soundEnabled);
        }
        return;
      }

      if (isControlCenterOpen) {
        if (handleOverlaySpatialNav('[data-tv-overlay="control-center"]', e.key)) {
          e.preventDefault();
          tvAudio.playFocus(settings.soundEnabled);
        }
        return;
      }

      if (isAppGridOpen) {
        const cols = 6;
        if (e.key === 'ArrowRight') {
          e.preventDefault();
          tvAudio.playFocus(settings.soundEnabled);
          setGridIndex((i) => (i + 1) % visibleApps.length);
        } else if (e.key === 'ArrowLeft') {
          e.preventDefault();
          tvAudio.playFocus(settings.soundEnabled);
          setGridIndex((i) => (i - 1 + visibleApps.length) % visibleApps.length);
        } else if (e.key === 'ArrowDown') {
          e.preventDefault();
          tvAudio.playFocus(settings.soundEnabled);
          setGridIndex((i) => Math.min(visibleApps.length - 1, i + cols));
        } else if (e.key === 'ArrowUp') {
          e.preventDefault();
          if (gridIndex < cols) {
            tvAudio.playBack(settings.soundEnabled);
            setIsAppGridOpen(false);
            setFocusZone('dock');
          } else {
            tvAudio.playFocus(settings.soundEnabled);
            setGridIndex((i) => Math.max(0, i - cols));
          }
        } else if (e.key === 'Enter' || e.key === ' ') {
          e.preventDefault();
          const target = visibleApps[gridIndex];
          if (target) handleLaunchApp(target);
        }
        return;
      }

      if (e.key === 'ArrowLeft') {
        e.preventDefault();
        tvAudio.playFocus(settings.soundEnabled);
        if (focusZone === 'dock') {
          setDockIndex((i) => (i - 1 + dockApps.length) % dockApps.length);
        } else if (focusZone === 'topShelf') {
          setShelfIndex((i) => (i - 1 + shelfItems.length) % shelfItems.length);
        }
      } else if (e.key === 'ArrowRight') {
        e.preventDefault();
        tvAudio.playFocus(settings.soundEnabled);
        if (focusZone === 'dock') {
          setDockIndex((i) => (i + 1) % dockApps.length);
        } else if (focusZone === 'topShelf') {
          setShelfIndex((i) => (i + 1) % shelfItems.length);
        }
      } else if (e.key === 'ArrowUp') {
        e.preventDefault();
        tvAudio.playFocus(settings.soundEnabled);
        if (focusZone === 'dock') {
          setFocusZone('topShelf');
        } else if (focusZone === 'topShelf') {
          setFocusZone('topBar');
        }
      } else if (e.key === 'ArrowDown') {
        e.preventDefault();
        tvAudio.playFocus(settings.soundEnabled);
        if (focusZone === 'topBar') {
          setFocusZone('topShelf');
        } else if (focusZone === 'topShelf') {
          setFocusZone('dock');
        } else if (focusZone === 'dock') {
          setGridIndex(0);
          setIsAppGridOpen(true);
        }
      } else if (e.key === 'Enter' || e.key === ' ') {
        e.preventDefault();
        if (focusZone === 'topBar') {
          tvAudio.playSelect(settings.soundEnabled);
          setIsControlCenterOpen(true);
        } else if (focusZone === 'topShelf') {
          handleSelectHero(activeHero);
        } else if (focusZone === 'dock') {
          handleLaunchApp(activeDockApp);
        }
      }
    };

    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [
    activeDockApp,
    activeHero,
    dockApps.length,
    focusZone,
    gridIndex,
    handleLaunchApp,
    handleSelectHero,
    isAppGridOpen,
    isControlCenterOpen,
    isScreensaverActive,
    launchedApp,
    launchedHero,
    settings.soundEnabled,
    shelfItems.length,
    visibleApps,
  ]);

  const ambientPrimary =
    focusZone === 'topShelf' ? activeHero.accentColor : activeDockApp?.accentColor ?? '#38bdf8';
  const ambientSecondary =
    focusZone === 'topShelf' ? activeHero.secondaryColor : '#1e1b2e';

  return (
    <div
      className="relative w-screen h-screen overflow-hidden bg-[#07080c] text-white"
      style={{ filter: `brightness(${settings.brightness}%)` }}
    >
      {/* Full-bleed Dynamic Atmospheric Backdrop */}
      <div className="pointer-events-none absolute inset-0 z-0 transition-all duration-700">
        <div
          className="absolute -top-24 left-[12%] w-[52vw] h-[52vw] rounded-full blur-[150px] opacity-30 transition-colors duration-700"
          style={{ backgroundColor: ambientPrimary }}
        />
        <div
          className="absolute bottom-[-18%] right-[8%] w-[56vw] h-[56vw] rounded-full blur-[160px] opacity-35 transition-colors duration-700"
          style={{ backgroundColor: ambientSecondary }}
        />
        <div className="absolute inset-0 bg-[radial-gradient(ellipse_at_top,rgba(255,255,255,0.06),rgba(0,0,0,0.68)_75%)]" />
      </div>

      {/* Auto-Scaled TV Stage (Adapts automatically to 720p, 1080p, 4K UHD & TV Overscan) */}
      <div
        className="relative z-10 origin-top-left flex flex-col justify-between"
        style={{
          width: tvMetrics.stageWidth,
          height: tvMetrics.stageHeight,
          transform: `scale(${tvMetrics.scaleFactor})`,
          padding: `${settings.overscanPercent}%`,
        }}
      >
        <TopBar
          settings={settings}
          activeProfile={activeProfile}
          isFocused={focusZone === 'topBar'}
          onFocusTopBar={() => setFocusZone('topBar')}
          onOpenControlCenter={() => {
            tvAudio.playSelect(settings.soundEnabled);
            setIsControlCenterOpen(true);
          }}
        />

        <main className="relative z-20 flex-1 flex flex-col justify-center">
          <TopShelf
            shelfTitle={shelfSourceApp?.shelfTitle ?? 'Featured'}
            items={shelfItems}
            focusedIndex={safeShelfIndex}
            isZoneFocused={focusZone === 'topShelf'}
            onFocusItem={(idx) => {
              setFocusZone('topShelf');
              setShelfIndex(idx);
            }}
            onSelectItem={handleSelectHero}
          />
        </main>

        <Dock
          apps={dockApps}
          focusedIndex={safeDockIndex}
          isZoneFocused={focusZone === 'dock'}
          glassStyle={settings.glassStyle}
          dockLayout={settings.dockLayout}
          onFocusApp={(idx) => {
            setFocusZone('dock');
            setDockIndex(idx);
          }}
          onLaunchApp={handleLaunchApp}
          onToggleAppGrid={() => {
            tvAudio.playSelect(settings.soundEnabled);
            setIsAppGridOpen(true);
          }}
        />

        {settings.showRemoteHints && !isAppGridOpen && !isControlCenterOpen && (
          <div className="pointer-events-none fixed bottom-1.5 left-1/2 -translate-x-1/2 z-30 flex items-center gap-3 text-[10px] font-medium text-white/35 tracking-wide">
            <span>{tvMetrics.resolutionTag}</span>
            <span>•</span>
            <span>Arrows: Navigate</span>
            <span>•</span>
            <span>Enter: Open</span>
            <span>•</span>
            <span>Down: All Apps</span>
            <span>•</span>
            <span>C: Control Center</span>
          </div>
        )}

        <AppGrid
          isOpen={isAppGridOpen}
          apps={visibleApps}
          dockAppIds={dockApps.map((a) => a.id)}
          focusedIndex={gridIndex}
          isZoneFocused={isAppGridOpen}
          glassStyle={settings.glassStyle}
          ramCleanNote={ramCleanNote}
          onClose={() => {
            tvAudio.playBack(settings.soundEnabled);
            setIsAppGridOpen(false);
            setFocusZone('dock');
          }}
          onFocusApp={(idx) => setGridIndex(idx)}
          onLaunchApp={handleLaunchApp}
          onTogglePinToDock={handleTogglePinToDock}
          onCleanMemory={handleCleanMemory}
        />

        <ControlCenter
          isOpen={isControlCenterOpen}
          settings={settings}
          tvMetrics={tvMetrics}
          isAndroidTv={isAndroidTv}
          ramCleanNote={ramCleanNote}
          onClose={() => {
            tvAudio.playBack(settings.soundEnabled);
            setIsControlCenterOpen(false);
          }}
          onUpdateSettings={updateSettings}
          onTriggerScreensaver={() => setIsScreensaverActive(true)}
          onCleanMemory={handleCleanMemory}
          onOpenAndroidSettings={(section) => openNativeSettings(section)}
        />

        <AppLaunchModal
          selectedHero={launchedHero}
          selectedApp={launchedApp}
          settings={settings}
          isAndroidTv={isAndroidTv}
          onUpdateSettings={updateSettings}
          onOpenAndroidSettings={() => openNativeSettings('all')}
          onOpenPlayStore={() => launchNativeApp('com.android.vending')}
          onClose={() => {
            tvAudio.playBack(settings.soundEnabled);
            setLaunchedHero(null);
            setLaunchedApp(null);
          }}
        />

        <Screensaver
          isActive={isScreensaverActive}
          onWake={() => {
            tvAudio.playBack(settings.soundEnabled);
            setIsScreensaverActive(false);
          }}
        />
      </div>
    </div>
  );
};

export default App;
