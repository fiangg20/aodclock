# AOD Clock

Toggle your phone's Always-On Display from an app or a Quick Settings tile, and open a full-screen expressive clock.

## Build the APK on GitHub (no Android Studio)

1. Unzip the file. Open the unzipped folder until you see `app`, `build.gradle.kts` and `settings.gradle.kts`.
2. Go to github.com/new, type a name, click **Create repository**.
3. Click **uploading an existing file**. Select everything INSIDE the folder (not the folder itself), drag it into the page, wait until it finishes, then click **Commit changes**.
4. Click the **Actions** tab. Wait 3 to 6 minutes for a green check. (If nothing starts, click the workflow name, then **Run workflow**.)
5. Open the repo's **Releases** page (`github.com/<user>/<repo>/releases/latest`) in the browser on your phone, download `AODClock.apk`, install it and allow "install unknown apps" if Android asks.

## One-time setup for the AOD switch

Android only lets an app change the AOD setting after this permission is granted over adb (USB or Wireless debugging):

```
adb shell pm grant com.fiangg.aodclock android.permission.WRITE_SECURE_SETTINGS
```

After that, the switch in the app and the "AOD" Quick Settings tile both work.

## Notes

- Debug build, signed with the debug key. Personal use only, not for the Play Store.
- The phone must have an AOD-capable screen. On phones without AOD the setting changes but nothing shows.
- The wide black variable font (Roboto Flex) is downloaded by the workflow. If the download fails, the app uses the default font and still works.
