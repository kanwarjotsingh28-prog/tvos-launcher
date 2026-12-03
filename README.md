# tvOS Launcher (Fastway IPTV & Android TV Edition)

A tvOS-inspired custom TV launcher with Liquid Glass UI, Top Shelf hero cards, D-pad remote navigation, Control Center, and automatic TV resolution scaling (`720p HD`, `1080p FHD`, `4K UHD` + HDMI overscan safe-area).

## Features
- **Exact Reel Layout**: Top-right frosted clock & Control Center pill, Top Shelf hero cards (`Smoke`, `The Buccaneers`, `Severance`, `Silo`, `Foundation`), upward chevron indicator, and 6-tile Liquid Glass dock (`YouTube`, `Media Player`, `Apple TV`, `Prime Video`, `Play Store`, `Settings`).
- **Fastway IPTV Ready**: Built-in Fastway IPTV tile & automatic Android TV package detection (`com.iptvclient.android.fastway` / `com.aetherss.fastway` + all installed Leanback/TV apps via `PackageManager`).
- **Automatic TV Resolution Scaling**: Dynamically adapts layout scale to any TV panel (`720p`, `1080p`, `1440p`, `4K UHD`) and handles HDMI hot-plug changes + TV overscan safe-area (`0%`, `2%`, `4%`).
- **Control Center (`C` or TV `MENU` button)**: Switch Glass Themes (`Liquid Glass`, `Frosted`, `OLED Dark`), Dock Layouts (`6-Tile Dock` / `9-Tile Grid`), Profiles (`Living Room`, `Cinema Pro`, `Kids Mode`), Wi-Fi/Bluetooth/Settings shortcuts, Display Scaling, Clean TV, and Aerial Standby.

## Run Interactive Preview in Browser
```powershell
npm install
npm run dev
```

Remote controls in browser:
- **Arrow Keys**: D-Pad Up / Down / Left / Right
- **Enter / Space**: Select / Launch
- **Down from Dock**: Open Widgets & All Apps Grid
- **C**: Toggle Control Center
- **H / Escape / Backspace**: Home / Back

## Build Android TV APK for Fastway IPTV Box
1. Sync the production web bundle into the Android TV project:
   ```powershell
   .\scripts\sync-android-assets.ps1
   ```
2. Build the APK using **Android Studio** (open the `android-tv/` folder and click **Build > Build Bundle(s) / APK(s) > Build APK(s)**), **or** push to GitHub to run `.github/workflows/build-android-apk.yml` and download `tvos-fastway-launcher-apk`.
3. Install onto your Fastway IPTV box via USB or ADB:
   ```powershell
   adb connect <FASTWAY_BOX_IP>:5555
   adb install -r android-tv/app/build/outputs/apk/debug/app-debug.apk
   ```
4. Press the **Home** button on your Fastway remote and select **tvOS Launcher → Always** (or set it as default Home app in Android TV Settings).
