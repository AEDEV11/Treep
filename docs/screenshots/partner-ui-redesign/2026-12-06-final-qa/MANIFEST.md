# Treep Partner UI/UX Redesign — Final QA Visual Evidence Manifest (2026-12-06)

## Storage & Sandbox Note

All 35 Compose Preview PNGs and 7 non-PII baseline physical-device PNGs listed below were **actually rendered and captured** during this verification run by Android Studio's `studio_render_compose_preview` (Layoutlib) and `studio_ui_state` (`samsung SM-A366B`, `1080x2340`).

Android Studio's IDE shell sandbox (`isSandboxed: true`) prevents automated shell commands from reading the host's `~/.gemini/antigravity-acp/brain/.../.system_generated/steps/` directory to copy binary PNGs directly into this workspace folder. No PNG was fabricated, and no existing owner screenshot under `docs/screenshots/` was overwritten.

Two baseline physical-device captures (`Profile` and `Drivers`, steps `44` and `76`) displayed real owner account details and are **intentionally excluded** from this manifest to prevent committing PII.

## 1. Rendered Compose Preview Captures (Post-Fix, Synthetic Fixtures, 35 PNGs)

Rendered from `android/app-partner/src/main/java/com/aedev/treep/partner/PartnerScreenPreviews.kt` and `PartnerOperationsSummary.kt` after all visual and functional defect fixes:

| Target File (under `previews/`) | Screen / State | Locale / Mode / Scale | Host Rendered Artifact Path |
| :--- | :--- | :--- | :--- |
| `01-dashboard-populated-light.png` | Dashboard — populated KPIs & quick actions | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/207/media_0.png` |
| `02-dashboard-populated-dark.png` | Dashboard — populated KPIs & quick actions | `en` / Dark / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/208/media_0.png` |
| `03-dashboard-populated-large-font.png` | Dashboard — equal-height KPI cards verified | `en` / Light / 1.3x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/235/media_0.png` |
| `04-dashboard-populated-filipino.png` | Dashboard — populated KPIs & quick actions | `fil` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/210/media_0.png` |
| `05-dashboard-kpi-high-figures.png` | Operations summary KPI fixture (5-digit figures) | `en` / Light / 360dp | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/232/media_0.png` |
| `06-dashboard-loading.png` | Dashboard — skeleton loading state | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/211/media_0.png` |
| `07-dashboard-empty-setup.png` | Dashboard — zeroed KPIs & Finish Setup readiness card | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/212/media_0.png` |
| `08-dashboard-refresh-error.png` | Dashboard — stale-data warning banner + Refresh action | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/213/media_0.png` |
| `09-manage-tab.png` | Manage tab — operational shortcuts | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/172/media_0.png` |
| `10-trips-list.png` | Trips tab — Published & Draft trip cards (single top bar) | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/173/media_0.png` |
| `11-trip-draft-step-1-route-assignment.png` | Guided trip draft — Step 1 (Route & assignment) | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/179/media_0.png` |
| `12-trip-draft-step-2-schedule.png` | Guided trip draft — Step 2 (Schedule & capacity) | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/180/media_0.png` |
| `13-trip-draft-step-3-review.png` | Guided trip draft — Step 3 (Review draft) | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/181/media_0.png` |
| `14-date-picker-dialog.png` | Trip date picker dialog surface | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/236/media_0.png` |
| `15-time-picker-dialog.png` | Trip 24-hour time picker dialog surface | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/242/media_0.png` |
| `16-vehicles-list.png` | Vehicles list — Active & Inactive cards | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/157/media_0.png` |
| `17-vehicle-edit-form.png` | Vehicle registration / editing form | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/184/media_0.png` |
| `18-drivers-list.png` | Drivers & memberships list (non-overlapping badges) | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/174/media_0.png` |
| `19-assignments-list.png` | Driver–vehicle assignments list | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/186/media_0.png` |
| `20-assignment-create.png` | Driver–vehicle assignment creation | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/187/media_0.png` |
| `21-routes-and-fares-list.png` | Routes and fares list | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/175/media_0.png` |
| `22-route-editor.png` | Route editor — numbered stops, compact reorder actions, fare matrix | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/188/media_0.png` |
| `23-locality-search-sheet.png` | Searchable approved locality selection sheet | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/189/media_0.png` |
| `24-manual-bookings-list.png` | Manual bookings list & seat availability summary | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/176/media_0.png` |
| `25-manual-booking-form.png` | Add/edit manual booking form (PHP 0.00 fee summary) | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/190/media_0.png` |
| `26-passenger-manifest.png` | Passenger manifest (Confirmed & Cancelled rows) | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/177/media_0.png` |
| `27-profile-tab-english.png` | Profile tab — full organization | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/191/media_0.png` |
| `28-profile-tab-filipino.png` | Profile tab — Filipino localization | `fil` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/192/media_0.png` |
| `29-profile-language-dialog.png` | Preferred language dialog surface with Selected badge | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/238/media_0.png` |
| `30-account-settings.png` | Account Settings (shared identity flow) | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/195/media_0.png` |
| `31-verification-status.png` | Verification Status — Additional Information Required | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/196/media_0.png` |
| `32-partner-onboarding.png` | Partner Onboarding — Step 1 | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/197/media_0.png` |
| `33-driver-invitations.png` | Operator Driver Invitations | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/198/media_0.png` |
| `34-assigned-driver-invitation.png` | Assigned Driver Invitation Token Entry | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/199/media_0.png` |
| `35-account-type-selection.png` | Partner Account Type Selection | `en` / Light / 1.0x | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/155/media_0.png` |

## 2. Baseline Physical-Device Captures (Pre-Fix Installed Build, `samsung SM-A366B`, 7 Non-PII PNGs)

Captured read-only via `studio_ui_state` on the owner-installed `com.aedev.treep.partner.dev` build **prior to** applying the visual QA fixes in this run (useful for before/after comparison; the rebuilt APK has not been installed on the device):

| Target File (under `device-baseline/`) | Screen on `samsung SM-A366B` | Host Captured Artifact Path |
| :--- | :--- | :--- |
| `01-device-baseline-dashboard.png` | Dashboard (baseline pre-fix) | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/23/media_0.png` |
| `02-device-baseline-trips-draft-step1.png` | Trips Draft Step 1 (showing pre-fix double top bar) | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/58/media_0.png` |
| `03-device-baseline-manage.png` | Manage tab (baseline pre-fix) | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/62/media_0.png` |
| `04-device-baseline-vehicles.png` | Vehicles list (synthetic plate `TSTVEH001`, baseline pre-fix) | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/66/media_0.png` |
| `05-device-baseline-assignments.png` | Assignments list (empty state, baseline pre-fix) | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/82/media_0.png` |
| `06-device-baseline-routes-list.png` | Routes list (synthetic route, baseline pre-fix) | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/88/media_0.png` |
| `07-device-baseline-route-editor.png` | Route editor (showing pre-fix stacked full-width stop buttons) | `~/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps/92/media_0.png` |

## 3. Optional Host Export Command (Run Outside Sandbox)

To materialize all 42 verified PNG files into this directory from a regular host terminal:

```bash
DIR="docs/screenshots/partner-ui-redesign/2026-12-06-final-qa"
STEPS="$HOME/.gemini/antigravity-acp/brain/5397eaca-f5e9-4980-b200-2c881b6f30db/.system_generated/steps"
mkdir -p "$DIR/previews" "$DIR/device-baseline"

declare -A PREVIEWS=(
  [01-dashboard-populated-light.png]=207 [02-dashboard-populated-dark.png]=208
  [03-dashboard-populated-large-font.png]=235 [04-dashboard-populated-filipino.png]=210
  [05-dashboard-kpi-high-figures.png]=232 [06-dashboard-loading.png]=211
  [07-dashboard-empty-setup.png]=212 [08-dashboard-refresh-error.png]=213
  [09-manage-tab.png]=172 [10-trips-list.png]=173
  [11-trip-draft-step-1-route-assignment.png]=179 [12-trip-draft-step-2-schedule.png]=180
  [13-trip-draft-step-3-review.png]=181 [14-date-picker-dialog.png]=236
  [15-time-picker-dialog.png]=242 [16-vehicles-list.png]=157
  [17-vehicle-edit-form.png]=184 [18-drivers-list.png]=174
  [19-assignments-list.png]=186 [20-assignment-create.png]=187
  [21-routes-and-fares-list.png]=175 [22-route-editor.png]=188
  [23-locality-search-sheet.png]=189 [24-manual-bookings-list.png]=176
  [25-manual-booking-form.png]=190 [26-passenger-manifest.png]=177
  [27-profile-tab-english.png]=191 [28-profile-tab-filipino.png]=192
  [29-profile-language-dialog.png]=238 [30-account-settings.png]=195
  [31-verification-status.png]=196 [32-partner-onboarding.png]=197
  [33-driver-invitations.png]=198 [34-assigned-driver-invitation.png]=199
  [35-account-type-selection.png]=155
)
for name in "${!PREVIEWS[@]}"; do
  cp "$STEPS/${PREVIEWS[$name]}/media_0.png" "$DIR/previews/$name"
done

declare -A DEVICE=(
  [01-device-baseline-dashboard.png]=23 [02-device-baseline-trips-draft-step1.png]=58
  [03-device-baseline-manage.png]=62 [04-device-baseline-vehicles.png]=66
  [05-device-baseline-assignments.png]=82 [06-device-baseline-routes-list.png]=88
  [07-device-baseline-route-editor.png]=92
)
for name in "${!DEVICE[@]}"; do
  cp "$STEPS/${DEVICE[$name]}/media_0.png" "$DIR/device-baseline/$name"
done
```
