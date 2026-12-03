import { useEffect, useState } from 'react';
import { getNativeDisplayInfo, NativeDisplayInfo } from '../bridge/androidBridge';

export interface TvViewportMetrics {
  viewportWidth: number;
  viewportHeight: number;
  physicalWidth: number;
  physicalHeight: number;
  refreshRate: number;
  resolutionTag: string;
  scaleFactor: number;
  stageWidth: string;
  stageHeight: string;
}

const DESIGN_BASE_WIDTH = 1366;
const DESIGN_BASE_HEIGHT = 768;

function classifyResolution(width: number, height: number): string {
  const maxDim = Math.max(width, height);
  const minDim = Math.min(width, height);
  if (maxDim >= 3840 || minDim >= 2160) return '4K UHD';
  if (maxDim >= 2560 || minDim >= 1440) return '1440p QHD';
  if (maxDim >= 1920 || minDim >= 1080) return '1080p FHD';
  if (maxDim >= 1280 || minDim >= 720) return '720p HD';
  return `${width}×${height}`;
}

export function useTvResolution(manualScaleOverride?: 'auto' | '720p' | '1080p' | '4k'): TvViewportMetrics {
  const [metrics, setMetrics] = useState<TvViewportMetrics>(() => {
    const w = typeof window !== 'undefined' ? window.innerWidth : 1920;
    const h = typeof window !== 'undefined' ? window.innerHeight : 1080;
    return computeMetrics(w, h, getNativeDisplayInfo(), manualScaleOverride);
  });

  useEffect(() => {
    const recalc = (nativeOverride?: NativeDisplayInfo | null) => {
      const nativeInfo = nativeOverride ?? getNativeDisplayInfo();
      setMetrics(
        computeMetrics(window.innerWidth, window.innerHeight, nativeInfo, manualScaleOverride)
      );
    };

    const handleResize = () => recalc();
    recalc();
    window.addEventListener('resize', handleResize);
    window.onAndroidDisplayChanged = (json: string) => {
      try {
        const parsed = JSON.parse(json) as NativeDisplayInfo;
        recalc(parsed);
      } catch {
        recalc();
      }
    };

    return () => {
      window.removeEventListener('resize', handleResize);
      delete window.onAndroidDisplayChanged;
    };
  }, [manualScaleOverride]);

  return metrics;
}

function computeMetrics(
  viewportWidth: number,
  viewportHeight: number,
  nativeInfo: NativeDisplayInfo | null,
  overrideMode?: 'auto' | '720p' | '1080p' | '4k'
): TvViewportMetrics {
  const safeW = Math.max(320, viewportWidth);
  const safeH = Math.max(240, viewportHeight);

  const dpr = typeof window !== 'undefined' ? window.devicePixelRatio || 1 : 1;
  const physicalWidth = nativeInfo?.width ?? Math.round(safeW * dpr);
  const physicalHeight = nativeInfo?.height ?? Math.round(safeH * dpr);
  const refreshRate = nativeInfo?.refreshRate ? Math.round(nativeInfo.refreshRate) : 60;

  let scaleFactor = Math.min(safeW / DESIGN_BASE_WIDTH, safeH / DESIGN_BASE_HEIGHT);

  if (overrideMode === '720p') {
    scaleFactor = Math.min(safeW / 1280, safeH / 720);
  } else if (overrideMode === '1080p') {
    scaleFactor = Math.min(safeW / 1440, safeH / 810);
  } else if (overrideMode === '4k') {
    scaleFactor = Math.min(safeW / 1600, safeH / 900);
  }

  // Clamp within sensible bounds so even narrow browser windows remain usable
  scaleFactor = Math.max(0.45, Math.min(3.5, Number(scaleFactor.toFixed(4))));

  return {
    viewportWidth: safeW,
    viewportHeight: safeH,
    physicalWidth,
    physicalHeight,
    refreshRate,
    resolutionTag: nativeInfo?.label || classifyResolution(physicalWidth, physicalHeight),
    scaleFactor,
    stageWidth: `${(100 / scaleFactor).toFixed(4)}%`,
    stageHeight: `${(100 / scaleFactor).toFixed(4)}%`,
  };
}
