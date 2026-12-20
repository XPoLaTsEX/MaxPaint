# Families policy checklist - Max Paint

| Item | Answer / status |
|---|---|
| Target audience (App content > Target audience) | Ages 5 and under only. Not "appeals to children" ambiguity: children are the only audience. |
| Teacher Approved / Designed for Families | Opt in once target audience is set. |
| Privacy policy | release/privacy-policy.html, publish on GitHub Pages, paste URL in Play Console. Fill in CONTACT_EMAIL first. |
| Ads | "No, my app does not contain ads". No ads SDK. |
| Third-party SDKs | None (no libraries in app/build.gradle). Families Self-Certified SDK list: n/a. |
| Data safety | No data collected, no data shared. Encryption in transit: n/a (no network). Deletion: data stays on device, removed on uninstall. |
| Permissions | None requested. No INTERNET (check: `aapt2 dump permissions`). |
| Content rating (IARC) | Answer "no" to violence, sexuality, language, gambling, user interaction, sharing location, purchases. Expect "Everyone / PEGI 3". |
| User-generated content shared | No (drawings stay on device). |
| In-app purchases / external links | None. The only system link is the parent-only settings button in the setup screen, behind first-launch setup. |
| Neutral age screen | Not needed (children-only audience). |
| News app / government app / health | No. |
| Financial features, account creation | No. |
| Ads ID declaration | No ads ID used (targetSdk 36: answer "No"). |
| Lock task / screen pinning | Uses standard Activity.startLockTask (screen pinning), no device admin. |
