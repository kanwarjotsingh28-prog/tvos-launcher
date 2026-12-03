export type GlassStyle = 'liquid' | 'frosted' | 'oled';
export type DockLayout = 'standard6' | 'compact9';
export type FocusZone = 'topBar' | 'topShelf' | 'dock' | 'appGrid' | 'controlCenter';
export type ResolutionMode = 'auto' | '720p' | '1080p' | '4k';

export interface HeroItem {
  id: string;
  title: string;
  subtitle: string;
  badge?: string;
  year?: string;
  rating?: string;
  genre?: string;
  description: string;
  accentColor: string;
  secondaryColor: string;
  artVariant:
    | 'smoke'
    | 'buccaneers'
    | 'severance'
    | 'silo'
    | 'foundation'
    | 'yt-tech'
    | 'yt-setup'
    | 'yt-cinema'
    | 'prime-fallout'
    | 'prime-boys'
    | 'prime-reacher'
    | 'media-dune'
    | 'media-blade'
    | 'media-interstellar'
    | 'play-featured'
    | 'play-games'
    | 'settings-glass'
    | 'settings-remote'
    | 'netflix-stranger'
    | 'netflix-wednesday'
    | 'disney-mandalorian'
    | 'disney-insideout'
    | 'spotify-chill'
    | 'spotify-ambient';
}

export interface TvApp {
  id: string;
  name: string;
  packageName?: string;
  iconBase64?: string;
  category: 'Streaming' | 'Live TV' | 'Music' | 'Media' | 'Gaming' | 'System';
  accentColor: string;
  shelfTitle: string;
  heroItems: HeroItem[];
  kidsAllowed?: boolean;
}

export interface UserProfile {
  id: 'default' | 'personal' | 'kids';
  name: string;
  avatarEmoji: string;
  accent: string;
  isKids?: boolean;
}

export interface LauncherSettings {
  glassStyle: GlassStyle;
  dockLayout: DockLayout;
  soundEnabled: boolean;
  showRemoteHints: boolean;
  pinTopShelf: boolean;
  brightness: number;
  volume: number;
  wifiConnected: boolean;
  bluetoothConnected: boolean;
  doNotDisturb: boolean;
  sleepTimerMinutes: number | null;
  activeProfileId: UserProfile['id'];
  overscanPercent: 0 | 2 | 4;
  resolutionMode: ResolutionMode;
}
