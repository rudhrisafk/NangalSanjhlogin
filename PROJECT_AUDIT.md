# PROJECT_AUDIT — Nangal Seva

Status values: NOT STARTED / IN PROGRESS / BLOCKED / VERIFIED / IMPLEMENTED BUT NOT VERIFIED / NOT APPLICABLE
Nothing below is VERIFIED: the app has not been compiled, run on a device, or tested by me.

## Security
| Item | Status | Note |
|---|---|---|
| OpenRouter key removed from source (now `local.properties` → BuildConfig) | IMPLEMENTED BUT NOT VERIFIED | Old key was public in git history: **must be rotated** |
| `allowBackup=false` | IMPLEMENTED BUT NOT VERIFIED | |
| App Check (Play Integrity release / Debug only in debug builds) | IMPLEMENTED BUT NOT VERIFIED | Must be enabled in Firebase console |
| Firestore rules | IMPLEMENTED BUT NOT VERIFIED | Draft in `firestore.rules`, never deployed or tested |
| Admin passcode hardcoded in app | NOT STARTED | Anyone can read it from the APK. Needs server-side check |
| Admin/role set from client | BLOCKED | Needs rules + Cloud Function |
| Worker rating written by seeker's client | NOT STARTED | Needs Cloud Function |
| Aadhaar stored as plain text | NOT STARTED | Needs encryption or removal; legal review (DPDP) |
| `isMinifyEnabled=false` | NOT STARTED | Enabling needs ProGuard rules + release testing |
| OpenRouter key still inside the APK (BuildConfig) | NOT STARTED | Real fix: call AI through a backend |

## Features
| Item | Status |
|---|---|
| Hindi / Punjabi / English, text size, themes, persisted | IMPLEMENTED BUT NOT VERIFIED |
| Pull-to-refresh, state restore, skeletons | IMPLEMENTED BUT NOT VERIFIED |
| Ratings + reviews list | IMPLEMENTED BUT NOT VERIFIED (old ratings have no review text) |
| In-app chat + inbox | IMPLEMENTED BUT NOT VERIFIED (no push notification for new messages) |
| Translate button (via OpenRouter) | IMPLEMENTED BUT NOT VERIFIED (needs internet + key) |
| Voice input (system speech recogniser) | IMPLEMENTED BUT NOT VERIFIED |
| In-app account deletion | IMPLEMENTED BUT NOT VERIFIED (sign-in removal may ask for a fresh login) |
| Admin screens translation | NOT IMPLEMENTED |
| Offline mode | NOT IMPLEMENTED |
| Crash reporting (Crashlytics) | NOT IMPLEMENTED |
| Privacy policy / terms | NOT IMPLEMENTED — REQUIRES PROFESSIONAL REVIEW |
| Automated tests | NOT IMPLEMENTED |

## Next steps
1. Build in Android Studio and fix compile errors.
2. Rotate OpenRouter key; test and publish Firestore rules.
3. Move admin passcode + AI key behind a backend.
4. Add Crashlytics, privacy policy, report/block for chat users.
