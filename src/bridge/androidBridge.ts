export interface NativeTvAppInfo {
  packageName: string;
  name: string;
  iconBase64?: string;
  isSystem?: boolean;
  isFastway?: boolean;
}

export interface NativeDisplayInfo {
  width: number;
  height: number;
  refreshRate: number;
  densityDpi: number;
  label: string;
}

export interface NativeMemoryInfo {
  totalMb: number;
  availableMb: number;
  usedPercent: number;
}

interface AndroidTVBridgeApi {
  getInstalledApps: () => string;
  launchApp: (packageName: string) => boolean;
  openAndroidSettings: (action: string) => void;
  getDisplayInfo: () => string;
  getMemoryInfo: () => string;
  cleanBackgroundProcesses: () => number;
}

declare global {
  interface Window {
    AndroidTVBridge?: AndroidTVBridgeApi;
    onAndroidDisplayChanged?: (json: string) => void;
  }
}

export function isRunningOnAndroidTv(): boolean {
  return typeof window !== 'undefined' && Boolean(window.AndroidTVBridge);
}

export function getNativeInstalledApps(): NativeTvAppInfo[] | null {
  try {
    if (!window.AndroidTVBridge?.getInstalledApps) return null;
    const json = window.AndroidTVBridge.getInstalledApps();
    const parsed = JSON.parse(json);
    return Array.isArray(parsed) ? parsed : null;
  } catch {
    return null;
  }
}

export function launchNativeApp(packageName?: string): boolean {
  if (!packageName || !window.AndroidTVBridge?.launchApp) return false;
  try {
    return window.AndroidTVBridge.launchApp(packageName);
  } catch {
    return false;
  }
}

export function openNativeSettings(section: 'wifi' | 'bluetooth' | 'display' | 'all'): boolean {
  if (!window.AndroidTVBridge?.openAndroidSettings) return false;
  try {
    window.AndroidTVBridge.openAndroidSettings(section);
    return true;
  } catch {
    return false;
  }
}

export function getNativeDisplayInfo(): NativeDisplayInfo | null {
  try {
    if (!window.AndroidTVBridge?.getDisplayInfo) return null;
    const json = window.AndroidTVBridge.getDisplayInfo();
    return JSON.parse(json) as NativeDisplayInfo;
  } catch {
    return null;
  }
}

export function getNativeMemoryInfo(): NativeMemoryInfo | null {
  try {
    if (!window.AndroidTVBridge?.getMemoryInfo) return null;
    const json = window.AndroidTVBridge.getMemoryInfo();
    return JSON.parse(json) as NativeMemoryInfo;
  } catch {
    return null;
  }
}

export function cleanNativeMemory(): number | null {
  try {
    if (!window.AndroidTVBridge?.cleanBackgroundProcesses) return null;
    return window.AndroidTVBridge.cleanBackgroundProcesses();
  } catch {
    return null;
  }
}
