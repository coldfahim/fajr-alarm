# Fajr Alarm

> Purpose
> A simple Android alarm that helps you wake up for Fajr prayer.

> Features
> - Fajr time is detected automatically from your location, or you can set it manually
> - Rings at Fajr time every day, also after a phone restart
> - Keeps ringing until you stop it by live camera verification (face in circle, turn right, turn left, smile, blink)
> - Use your own ringtone or audio file (for example Adhan)
> - Reminder before sleep to recite Ayatul Kursi and Durood, and to charge your phone if the battery is low
> - Camera light options for dark rooms
> - Bengali and English, can be changed at any time in settings

> Open for everyone
> Anyone can improve this project at any time, for the sake of the Ummah.
> The author does not claim ownership. It is shared freely under the MIT License: use it, change it, and share it.

## Limitations

- The app cannot confirm that wudu was actually done. It only checks live face movement on the camera.
- It cannot stop someone from powering off the phone or force stopping the app. Set battery usage of the app to "Unrestricted" on your phone.
- If the left/right turn is detected in the wrong direction, turn on "Swap left/right turn" in settings.

## Build

- Android Studio: open the project folder, then Build > Build APK(s).
- GitHub Actions: push to your repository, open the Actions tab, run "build-apk", and download the APK from Artifacts.
- Publishing a GitHub release with a tag like v2.0 builds the APK and attaches it to the release automatically.

## Contributing

Fork, improve, and open a pull request. Translations and new ideas are welcome. All text is in `Strings.kt`.
If you fork this project, change the repository link in `Ui.kt`.

## License

MIT
