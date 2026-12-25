# Host integration contract

| Field | Value |
| --- | --- |
| Saver ID | `heart-voyage` |
| Repository | `jeremykenedy/heart-voyage` |
| Package | `com.jeremykenedy.heartvoyage` |
| Dream | `com.jeremykenedy.heartvoyage/.VoyageDreamService` |
| Settings | `com.jeremykenedy.heartvoyage/.SettingsActivity` |
| APK | `heart-voyage.apk` |
| Checksum | `heart-voyage.apk.sha256` |
| Preview | `res/drawable-nodpi/screensaver_preview.jpg` |
| Schema | `content://com.jeremykenedy.heartvoyage.settings/schema` |
| Values | `content://com.jeremykenedy.heartvoyage.settings/settings` |

Use [the 1.0.0 release](https://github.com/jeremykenedy/heart-voyage/releases/tag/v1.0.0) and verify the APK against its checksum. The signing certificate SHA256 is `fb3bac86d1199a381de4556d0c4b5f9214d2ffa759b94e8ad6524490b6848150`.

Query the provider for accepted values, then write one key at a time. Settings apply when the next preview or dream begins.

```sh
adb -s YOUR_TV_IP:5555 shell content query --uri content://com.jeremykenedy.heartvoyage.settings/schema
adb -s YOUR_TV_IP:5555 shell content update --uri content://com.jeremykenedy.heartvoyage.settings/settings --bind key:s:palette --bind value:s:crimson
```

The provider exposes only visual preferences. Fire TV UI discovers the installed DreamService independently of its download catalog. For a new catalog pin, check the exact release size and digest, regenerate the preview from the reviewed scene, and verify selection, preview and Back on TV. The Toolkit registry uses the same ID, component and APK name.

The preview activity is `com.jeremykenedy.heartvoyage/.PreviewActivity`. API 23 is the minimum. The Apache-2.0 release APK has 95141 bytes. Its SHA-256 digest is `27e2c8c3913102833d49c2feb18ceb966133266182b213972884c76cc941d569`.
