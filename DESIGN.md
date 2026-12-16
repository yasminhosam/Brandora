# Brandora Design System (BDS)

**Status:** Living specification — Phases 0–3A, Dashboard v2, and Profile/Settings shipped; palette synchronized with the implementation on 2026-12-16; see §24.
**Version:** 0.4
**Date:** 2026-12-16
**Scope:** Android app (Jetpack Compose, Material 3), light and dark themes, phone and tablet.

---

## 0. How to read this document

This document is both an audit and a specification.

- **Part 1** describes the pre-revision baseline recorded by the original audit and the problems it found.
- **Part 2** defines the proposed Brandora identity and design tokens.
- **Part 3** specifies reusable components, navigation, screen layouts, data visualization, states, motion, and accessibility.
- **Part 4** gives a phased implementation plan and acceptance criteria.

The current code is the source of truth for behavior. This document is the source of truth for visual and interaction decisions. Where they conflict, behavior wins until the migration is complete.

---

# Part 1 — Audit

## 1. Executive summary

Brandora already has the raw ingredients of a good product: a real domain (catalog, orders, WhatsApp conversations, AI handoff, inventory, working hours), a thoughtful data layer, and a recognizable logo. The UI problem is not a lack of color. It is a lack of **system**:

1. **The theme is only half-wired.** `Type.kt` is dead code, there is no shape system, and the Material theme is created without typography or shapes. Every screen therefore invents its own hierarchy with `FontWeight` overrides and literal `dp` values.
2. **Two visual brands coexist.** Light mode is navy; dark mode is bright cyan. The logo's violet → navy → cyan gradient appears nowhere in the product. Switching themes feels like switching apps.
3. **Every screen has its own header.** There are at least five header patterns, including filled navy headers with 24 dp bottom corners, a single `TopAppBar`, plain large titles, and a centered auth lockup.
4. **The information architecture is unfinished.** “Home” is a 2×2 launcher grid, “Dashboard” is a placeholder, “Chats” is reachable only through a Home card, and “Customers” does not exist as a surface.
5. **States are duplicated, not designed.** There are 48 progress indicators, 16 retry strings, 50 `Card` calls, 70 `TextButton` calls, and at least six copies of centered empty/error layouts.

The proposal is **“The Calm Ledger”**: a business operating surface that feels precise, quiet, and trustworthy. Ink structure, paper-like surfaces, one terracotta accent for action, violet for AI, cyan only as a live signal, tabular numbers, and rules instead of floating cards. It keeps Brandora recognizable while replacing the generic dashboard vocabulary with a merchant's ledger vocabulary.

Color is used deliberately rather than sparingly. A single filled brand header anchors Home and Dashboard, auth carries a soft brand tint, and the Dashboard pairs one paper hero with a rules-based summary. The terracotta gradient is reserved for the Home header; everything else stays on paper. The goal is a product that feels branded and alive, without the current noise of 86 literal colors and five competing header styles.

## 2. Audit method and coverage

Reviewed:

- All Compose screens under `app/src/main/java/com/yasminhosam/brandora/`.
- Reusable components: `ProductsComponents.kt`, `OrdersComponents.kt`, `inbox/presentation/components.kt`, `ImportStepHeader.kt`, `AuthBrandHeader.kt`.
- Theme files: `Color.kt`, `Theme.kt`, `Type.kt`, `StatusStyle.kt`.
- Navigation: `AppNavHost.kt`, `AppBottomBar.kt`, `BrandoraRoot.kt`, `Routes.kt`, feature nav graphs.
- Resources: `values/strings.xml`, `values-ar/strings.xml`, `values/colors.xml`, `values/themes.xml`, launcher and logo vectors.
- Build configuration: Compose BOM, Material 3, icons-core only, Coil, no font resources.

Not reviewed: backend contracts beyond what the UI consumes, analytics, and performance traces.

## 3. Theme foundation audit

> **Historical audit (pre-revision).** §3.1–3.5 record the theme as it existed before the Terracotta revision. They are kept for the audit trail and should not be read as the current implementation. §3.6 records the current implementation status; `Color.kt` remains the source of truth for values.

### 3.1 `Color.kt`

**What existed (pre-revision)**

- 86 color literals.
- A light palette (`NavyPrimary #1E3A8A`, violet tertiary `#5B21B6`, blue-tinted background `#F4F6FB`, white surface).
- A dark palette (`CyanPrimary #38BDF8`, dark navy background `#0A1224`, surface `#111B33`).
- Full surface-container ramp for both themes.
- Semantic colors: success, warning, info, error, plus dark variants.
- Two parallel status models: `StatusLight` / `StatusDark` and the semantic colors they alias.
- A `HeroLight` / `HeroDark` palette that is **never used** anywhere in the UI.

**Findings**

| Finding | Impact |
|---|---|
| Light primary is navy, dark primary is bright cyan. | The two themes read as different brands; dark mode loses the navy identity. |
| Tertiary is violet in both themes, but `Info` is also violet. | AI, brand accent, and “In Progress” status are conflated. |
| `Hero` colors are dead code. | Suggests an abandoned dashboard direction; adds maintenance noise. |
| `TextMuted` is an alias of `onSurfaceVariant`, `Error` is an alias of `LightError`. | Two names for the same role; unclear which to use. |
| The logo's cyan `#38BDF8` is used as a full primary color in dark mode. | Cyan is too dominant for large surfaces and loses its “spark” meaning. |
| Backgrounds and surfaces are heavily blue-tinted. | Everything looks slightly cold and low-contrast; cards do not separate cleanly from the page. |
| No explicit `surfaceDim`, `surfaceBright`, `scrim`, or fixed roles in the scheme. | Material 3 falls back to defaults that may not match the custom palette. |

**What is good**

- Colors are centralized; there are effectively no color literals in feature code.
- Light/dark pairs exist for the main semantic states.
- The surface-container ramp is present, which is the right foundation for M3.

### 3.2 `Theme.kt`

**What existed (pre-revision)**

- `lightColorScheme` and `darkColorScheme` with primary, secondary, tertiary, error, surface, outline, and container roles.
- A `BrandoraExtendedColors` model with `StatusColors` and `HeroColors`, exposed through `BrandoraTheme.extended`.
- `BrandoraTheme` provides two composition locals and calls `MaterialTheme(colorScheme = ..., content = ...)`.

**Findings**

| Finding | Evidence | Impact |
|---|---|---|
| Typography is never passed to `MaterialTheme`. | `Theme.kt` lines 191–194 | `Type.kt` is unused; all text uses Material defaults plus local weight overrides. |
| Shapes are never passed to `MaterialTheme`. | no `Shapes` file or argument | 58 literal corner radii across feature code. |
| `BrandoraTheme.extended` is never read by UI. | grep finds no callers | Dead API; the actual accessor used is `MaterialTheme.extended` from `StatusStyle.kt`. |
| Two extended-color systems coexist. | `Theme.kt` `BrandoraExtendedColors` + `StatusStyle.kt` `ExtendedColors` | Duplicate status definitions, drift risk, confusing API. |
| `surfaceTint` is set to primary. | `Theme.kt` lines 39, 75 | M3 tonal elevation tints surfaces with brand color, fighting the flat ledger direction. |
| Dark scheme is not a tonal counterpart of the light scheme. | navy vs cyan | Theme switch is a brand switch. |
| Theme docs are stale. | `Theme.kt` line 176 says typography comes from the template | Misleads future contributors. |

### 3.3 `Type.kt`

**What existed (pre-revision)**

- A single `bodyLarge` override: 16 sp / 24 sp / 0.5 sp letter spacing, default family.
- Commented-out `titleLarge` and `labelSmall` examples from the Android Studio template.

**Findings**

- The file is **not referenced** by `Theme.kt`; it has no effect on the app.
- The app uses 11 Material text styles, but 78 explicit `FontWeight` overrides (45 `SemiBold`, 30 `Bold`, 2 `Normal`, 1 `Medium`). Hierarchy is being created ad hoc at call sites.
- Screen titles use `headlineMedium` on Home/Orders, `headlineSmall` on detail/auth/import, and `titleLarge` on import headers. There is no consistent title role.
- 11 sp `labelSmall` is used for status text and timestamps; this is below a comfortable reading size for dense business data.
- There is no numeric/tabular style, yet prices, totals, quantities, and counts are everywhere.
- No font family is declared. The product has no typographic identity beyond Roboto.

### 3.4 `StatusStyle.kt` / “ExtendedColors.kt”

The brief refers to `ExtendedColors.kt`; no such file exists. Extended colors are split across `Theme.kt` and `StatusStyle.kt`.

**What existed (pre-revision)**

- `StatusStyle(content, container)` and `ExtendedColors(textMuted, success, warning, info, danger)`.
- Convenience aliases: `pending = warning`, `approved = success`, `inProgress = info`, `cancelled = danger`.
- `MaterialTheme.extended` extension.

**Findings**

| Finding | Impact |
|---|---|
| `cancelled` maps to `danger`. | A normal terminal state looks like an error; cancelled and rejected are visually identical. |
| `inProgress` maps to violet `Info`. | Violet is also tertiary/AI, so “in progress” reads as an AI state. |
| `pending` and `approved` are aliases, not distinct tones. | No room for “needs review” vs “low stock” vs “awaiting customer”. |
| Only content/container pairs exist. | No border, icon, or on-container role; components hand-roll alpha variants. |
| Status badge shapes differ by feature. | Products use a 50% pill; Orders use 8 dp rounded rectangles. |

### 3.5 Theme-level severity

| Severity | Issue |
|---|---|
| **P0** | Typography not wired; no shape system. |
| **P0** | Two extended-color systems; `BrandoraTheme.extended` unused; hero palette dead. |
| **P0** | Light/dark themes are not tonal counterparts. |
| **P1** | Status semantics conflate cancelled/rejected, in-progress/AI. |
| **P1** | No numeric typography for money and quantities. |
| **P2** | Stale docs, template artifacts, unused resources. |

### 3.6 Current implementation status (2026-12-16)

The theme has since been migrated from the navy/indigo proposal to the Terracotta palette. `Color.kt` is authoritative.

**Migration completed**

- `Color.kt` centralizes the brand tokens in `BrandPalette` (`Ink`, `Terracotta`, `TerracottaDeep`, `Violet`, `Cyan`, `Amber`, `Paper`, `White`) and defines complete light and dark `ColorScheme`s, including `surfaceDim`, `surfaceBright`, the full surface-container ramp, inverse roles, and `scrim`.
- Light primary is Terracotta `#C2410C`; dark primary is a lighter apricot `#FB923C`; dark background is Brand Ink `#140F0C`. The schemes are now tonal translations of one another, and cyan is no longer a primary color.
- `surfaceTint` is `Color.Transparent` in both schemes, preserving the flat ledger direction.
- `StatusStyle.kt` is the single extended-color model: `success`, `warning`, `danger`, `info`, `neutral`, `ai`, `live`, each with `content`, `container`, `onContainer`, and `border`. `cancelled` and `inactive` map to `neutral`; AI and live have dedicated tones.
- `Theme.kt` passes typography and shapes to `MaterialTheme`, provides `BrandoraTheme.semantic`, and does not enable dynamic color. The unused `Hero` palette and the duplicate `BrandoraExtendedColors` model are gone.
- Feature screens use theme roles: no raw color literals remain in feature code, and `BrandoraTheme.semantic` is the accessor in use.

**Historical findings addressed**

- Two visual brands (navy light / cyan dark): resolved by the shared terracotta-ink tonal system.
- Cyan used as a primary color: resolved; it is no longer a primary, remaining a logo spark and the `live` tone.
- Violet conflated between AI and “In Progress”: resolved; `info` is slate-blue and `ai` is violet.
- Cancelled/rejected conflated as danger: resolved; cancelled is `neutral`.
- Typography and shapes not wired: resolved; both are passed to `MaterialTheme`.
- Two extended-color systems: resolved; `StatusStyle.kt` is the only model.

**Still open or not universal**

- One intentional raw color pair remains in the shared dark Home gradient (`#29201B → #3A2519` in `BrandoraHeaders.kt`); see §14.2. It is not a scheme role.
- `MaterialTheme.extended` remains only as a deprecated alias in `StatusStyle.kt`; no call sites use it.
- `BrandPalette.Amber` (`#F59E0B`) is defined but has no verified UI usage; `BrandPalette.Cyan` (`#38BDF8`) has no Kotlin call sites (the logo vectors use it, and the `live` tone has its own values).
- The pre-Compose window background resources (`values/colors.xml`, `values-night/colors.xml`) still hold `#F7F8FC` / `#0A0F1E` while their comments claim to mirror Paper/Ink. They are outside the Compose scheme and need a separate resource fix.
- This status confirms the color system, not every screen's layout or component conformance; Phase 3 screen work remains as recorded in §24.

## 4. Screen inventory

| Area | Screens | Notes |
|---|---|---|
| Auth | Login, Register, Forgot password, Reset password | Shared centered logo header. |
| Onboarding | Create business, Working hours | Business create is a 5-field form; working hours is a day list. |
| Home | Home launcher grid | 3 feature tiles; no business context. |
| Dashboard | Placeholder | “Dashboard coming soon.” |
| Products | Browse, Detail, Editor, Variant editor, Variant inventory, Category sheet, Stock dialog | One route with a compose state machine. |
| Orders | List, Detail, Create order form | List + detail + form. |
| Customers | **Missing** | Customer data only appears inside order detail and chat sheet. |
| Conversations | Inbox list, Chat | Reached from a Home card, not a tab. |
| Catalog import | Upload, Mapping, Validation, Preview, Result | 5-step flow with duplicated headers. |
| Settings | Profile, Settings | Business identity + app hub (payment/delivery, FAQs, theme, language, account, about). |

## 5. Screen-by-screen audit

### 5.1 Home (`HomeScreen.kt`)

**Current structure**

- Large “Home” title + “Quick access” subtitle.
- A 2-column `LazyVerticalGrid` of square tiles: Chats (with open-count badge), Import products, Working hours.
- Each tile is `surfaceVariant` with a 20 dp corner radius, a 36 dp primary icon at top-start, and a `titleMedium` label at bottom-start.

**Problems**

- The screen is a launcher, not a home. It does not answer the merchant's first questions: What happened today? What needs attention? What should I do next?
- The 2×2 grid leaves large empty areas and gives equal weight to “Import products” (occasional) and “Chats” (daily).
- The business name, today's sales, pending orders, low stock, and unread conversations are absent.
- `surfaceVariant` tiles with no border or elevation look like disabled controls.
- The badge is a hardcoded primary pill with 11 sp text; it has no “unread/urgent” semantics.
- “Chats” is the core daily workflow but is not in the bottom bar.

**Keep:** the friendly, low-chrome tone; the idea of quick access.

**Change:** replace the grid with an overview: business identity, a compact “Today” summary, a “Needs attention” list, quick actions, and recent activity.

### 5.2 Dashboard (`DashboardPlaceholderScreen.kt`)

- Centered “Dashboard” + “Dashboard coming soon.” on the background.
- No data, no skeleton, no action.
- It occupies a bottom-bar slot that could be used by Customers or Chats.

**Recommendation (revised):** keep the Dashboard slot but make it a real performance surface, distinct from Home. Home answers “what needs attention today?”; Dashboard answers “how is the business performing over time?”. Neither is a launcher grid.

### 5.3 Products (`ProductsScreen.kt`, `ProductsBrowseScreen.kt`, `ProductDetailScreen.kt`, editors, inventory)

**What works**

- Browse cards have a stable 84 dp image slot, name, price, and status badge.
- Skeletons exist for the initial list load.
- Category filters are visible and stateful.
- The editor has a sticky save/cancel bar and inline validation.
- Inventory is separated from product detail.

**Problems**

- **Header inconsistency:** Products is the only screen using `TopAppBar`; all other roots use plain titles, all details use filled navy headers.
- **Spacing:** the route pads content at 20 dp while other tabs use 16 dp.
- **Price is primary-colored.** This makes every price look like a link/action and competes with the actual primary action.
- **Status badge shape** is a 50% pill here but 8 dp in Orders.
- **Inactive = danger red.** Deactivation is a normal lifecycle state, not an error.
- **Category “manage” chip has an empty label**, only a leading `+` icon. Visually ambiguous; TalkBack relies on the icon description.
- **FAB clearance is a magic 72 dp spacer** at the end of the list.
- **Card-per-product** with 10 dp bottom padding creates a heavy, repetitive rhythm; a ledger row would scan faster.
- **Detail screen** is a stack of cards with `SectionHeader` titles; the primary action (Edit) is a `FilledTonalButton` inside the header card, while delete/deactivate is a text button. The action hierarchy is unclear.
- **Image actions** (make main, move up/down, delete) are icon buttons with no grouping or labels; destructive delete is one tap from a confirm dialog.
- **Variant list** uses `TextButton`s for Edit / Inventory / Deactivate, creating a wide action row that wraps awkwardly.
- **No search.** A merchant with hundreds of products can only filter by category and page through.

### 5.4 Orders (`OrdersScreen.kt`, `OrderDetailScreen.kt`, `OrderFormScreen.kt`)

**What works**

- Filter chips for status.
- Pull-to-refresh, pagination, and a clear empty state.
- Order row shows customer, status, item count, date, total, and low-stock badge.
- Detail has a customer card, review banner, item cards, notes, totals, and a sticky Approve/Reject action bar.
- Price-change and rejection dialogs are explicit.

**Problems**

- **Root header is plain**, detail header is a filled navy header with 24 dp bottom corners, and the form header is a third variant. Moving list → detail → form changes the visual frame three times.
- **Status chip sits on the navy header**; warning/success/error containers were designed for light surfaces, not for a dark navy background. Contrast and harmony are unreliable.
- **Cancelled maps to danger red**, so a normal cancelled order looks like a failure.
- **Low stock and status badges use 8 dp corners**; products use pills.
- **No search**, no date grouping, no “new since last visit” marker.
- **No customer avatar or conversation link** in the row; the merchant cannot jump to the chat that created the order.
- **Total is split** into amount + currency on two lines, which is harder to scan than a single formatted amount.
- **Detail header lacks an overflow menu** for secondary actions (open chat, copy phone, cancel).
- **Action bar** uses equal-weight Reject/Approve buttons; the destructive action is only distinguished by outline, and the primary action does not state the consequence (“Approve order”).
- **Order form** is a product picker + variant picker + line list; it has no search and uses `TextButton` for “change product”.

### 5.5 Customers

There is **no Customers screen** in the app. Customer data is fragmented:

- Order detail shows name/phone in a card.
- Chat shows a customer sheet with avatar, phone, AI toggle, and WhatsApp action.
- Order rows show a customer title.

**Impact:** the merchant cannot answer “Who are my customers?”, “What did this customer order before?”, or “Which customers need follow-up?” This is a core business-management gap, not just a visual one.

**Recommendation:** add a Customers surface with a searchable list and a customer detail that combines contact, order history, conversations, lifetime value, and editable notes. It is reached from Home, order detail, chat detail, and Dashboard rather than occupying a bottom-bar slot.

### 5.6 Conversations (`InboxScreen.kt`, `ChatScreen.kt`)

**What works**

- Inbox rows show avatar, name, last message, time, wants-to-buy, and needs-reply hints.
- Chat separates customer / owner / AI messages with distinct containers.
- AI handoff and purchase intent have dedicated banners.
- Composer handles length limits, send errors, and in-flight state.

**Problems**

- **Inbox is not a tab.** It is opened from a Home card, yet it is the most frequently used workflow. The back arrow in its header implies it is a detail screen.
- **Filled navy header with 24 dp corners** is used for a root-level list; Chat uses a different 28 dp header with a 4 dp shadow. Two headers for one flow.
- **Handoff banner uses `errorContainer`** (red) for an informational “handed over to you” state. It reads as a failure.
- **Needs reply is plain red text**, not a badge; it competes with the message preview and has no icon.
- **No unread count** in the list rows, only an open-chat count on the Home card.
- **No AI/handoff state in the row**, so the merchant cannot triage which chats are AI-handled.
- **Fixed 300 dp bubble width** does not adapt to tablets or large font scales.
- **Chat header shadow 4 dp** is the only shadowed header in the app.
- **Customer sheet** is a separate bottom sheet with an AI switch, but there is no customer profile/history.
- **No search** in the inbox.
- **Day separators** use `surfaceVariant` pills; fine, but not systematized.

### 5.7 Auth (`LoginScreen.kt`, `RegisterScreen.kt`, `ForgotScreen.kt`, `ResetScreen.kt`)

**What works**

- Clear single-column form.
- Inline validation with reserved supporting-text slots (avoids layout jump).
- Password visibility toggle, autofill content types, IME actions.
- Cooldown messaging for rate limits.
- Brand lockup on every auth screen.

**Problems**

- **Fixed logo size** (160×96 dp) and fixed top spacing; large font/small screens may push content.
- **Button height 52 dp with default pill shape**, while product/import buttons are 52 dp with 16 dp corners. No single button spec.
- **Error text appears in several places** (supporting text, invalid-credentials line, submit error, cooldown), with different type styles.
- **No dark/light logo consistency check** beyond the drawable-night swap; the night logo uses `#3B5BC4`, not the theme primary.
- **No branded splash/launch theme**; `themes.xml` is a light-only platform theme, so dark-mode launch can flash white.

### 5.8 Business creation (`BusinessScreen.kt`)

- 5 fields + primary button in a plain `Column` with no `verticalScroll` and no `imePadding`.
- On a small screen or with the keyboard open, the “Create business” button can be unreachable.
- This is the first screen after sign-up, so it is a high-risk first impression.
- Optional fields use a placeholder “Optional” but no helper text; the required/optional distinction is weak.

### 5.9 Working hours (`WorkingHoursScreen.kt`)

- Filled navy header with back + skip.
- Day cards use `surfaceVariant` and 16 dp corners.
- Switch per day; two outlined time buttons per open day.
- Save button at the bottom.
- Problems: header style is duplicated; time buttons can truncate at large font sizes; no “copy to all days” action; error text is plain red; no sticky save bar.

### 5.10 Catalog import (Upload, Mapping, Validation, Preview, Result)

**What works**

- A clear 5-step mental model.
- Upload drop zone with file card and format/size guidance.
- Mapping uses dropdowns and validation messages.
- Validation and preview show row-level detail.
- Result screen summarizes inserted/updated/unchanged/failed counts.

**Problems**

- **Header duplication:** `ImportStepHeader` exists but is used only in its own preview. Upload, Mapping, Validation, Preview, and Result each re-implement a filled navy header. Four of them show only “Step X of 5”; the shared header also draws segmented progress, so the flow looks different depending on the step.
- **Padding:** Upload uses 24 dp, Mapping/Validation use 16 dp, Result uses 16 dp. No single content width.
- **Step header title style** is `titleLarge` in inline headers and `headlineSmall` in the shared header.
- **Result screen** uses a colored circle with `onPrimary` icon for success/partial/error; the icon color is not derived from the semantic tone.
- **Progress:** upload uses a linear indicator; other steps use centered spinners; Products uses skeletons. Loading has no shared language.
- **Success** is a snackbar plus a result screen; the hierarchy between them is unclear.

### 5.11 Cross-screen header and layout map

| Screen | Header pattern | Content padding | Title style |
|---|---|---|---|
| Home | Plain large title on background | 16 dp | `headlineMedium` + Bold |
| Dashboard | Centered placeholder | 24 dp | `headlineSmall` + Bold |
| Orders | Plain large title | 16 dp | `headlineMedium` + Bold |
| Products | `TopAppBar` | 20 dp | default app bar |
| Order detail | Filled navy, 24 dp bottom corners | 16 dp | `headlineSmall` + Bold |
| Inbox | Filled navy, 24 dp bottom corners | 16 dp | `headlineSmall` + Bold |
| Chat | Filled navy, 28 dp bottom corners, 4 dp shadow | 12 dp | `titleMedium` + Bold |
| Order form | Filled navy, 24 dp bottom corners | 16 dp | `headlineSmall` + Bold |
| Working hours | Filled navy, 24 dp bottom corners | 16 dp | `headlineSmall` + Bold |
| Import (5 screens) | Filled navy, 24 dp bottom corners | 16/24 dp | `titleLarge` / `headlineSmall` |
| Product editor | Plain title inside scroll | 20 dp | `headlineSmall` |
| Auth | Centered logo + title | 24 dp | `headlineSmall` + Bold |
| Business create | Plain title | 24 dp | `headlineSmall` + Bold |

## 6. Cross-cutting inconsistencies

### 6.1 Color

- Light and dark themes are not tonal counterparts (navy vs cyan).
- Tertiary violet is used for both AI and “In Progress”.
- Cancelled and inactive are red, conflating state with error.
- Prices use primary color, conflating data with action.
- “Needs reply” uses plain `error` text without a container or icon.
- Handoff uses `errorContainer` for an informational state.
- Dark header text uses `onPrimary.copy(alpha = 0.85f)`; alpha values are hand-picked (0.85, 0.8, 0.7, 0.65, 0.4, 0.3, 0.14, 0.06).
- `Hero` palette is unused.

### 6.2 Typography

- 78 explicit `FontWeight` overrides; hierarchy is local, not systemic.
- `bodyLarge` letter spacing 0.5 sp is unusually wide for a 16 sp body; the app uses default 0.5 for all body text because Type.kt is dead, so this is inconsistent by accident.
- `labelSmall` 11 sp is used for status and timestamps; too small for dense business data.
- No tabular numerals; money columns do not align.
- No uppercase eyebrow/overline style; section labels are ad hoc.
- No Arabic font strategy despite `values-ar/strings.xml`.

### 6.3 Spacing and layout

- Screen gutters: 16 dp (Home, Orders, Inbox, detail), 20 dp (Products), 24 dp (auth, business, upload).
- Section gaps: 8, 12, 16, 20, 24, 32 dp, chosen per screen.
- Card padding: 12, 16, 20 dp.
- List row padding: 12/16, 16/16, 12/12.
- Button heights: 52 dp in 18 places, default 40 dp elsewhere, 48 dp in icon buttons.
- Fixed heights: 300 dp chat bubbles, 210 dp drop zone, 360 dp empty min-height, 84 dp product image.
- Magic numbers: 72 dp FAB clearance, 80 dp divider inset, 96 dp logo height, 5-image limit.

### 6.4 Shapes

58 literal corner radii in feature code:

| Radius | Count | Typical use |
|---|---|---|
| 16 dp | 24 | Buttons, cards, day cards, file cards |
| 12 dp | 23 | Banners, images, file thumbnails |
| 8 dp | 4 | Order status pills |
| 20 dp | 3 | Home tiles, drop zone, composer |
| 6 dp | 2 | Small image badges |
| 4 dp | 2 | Chat bubble tail, skeleton bars |
| 50% | several | Product status pills, avatars |

No `Shapes.kt`. Material components use their defaults; custom components use literals.

### 6.5 Duplicated components

| Pattern | Copies | Locations |
|---|---|---|
| Centered empty state | 4+ | Orders, Inbox, Products `EmptyState`, Order form `EmptyHint`, Variant inventory text |
| Centered error + retry | 6+ | Orders, Inbox, Order detail, Order form, Working hours, Result, Validation, Mapping |
| Status badge | 3 | Products `StatusBadge`, Orders `OrderStatusChip`, `LowStockBadge` |
| Filled navy header | 6 | Inbox, Order detail, Order form, Working hours, Upload, Mapping, Validation, Preview, Result |
| Text field wrapper | 2 | Products `Field`, auth/business raw `OutlinedTextField` |
| Section title | 3 | Products `SectionHeader`, Result `SectionTitle`, Order form `SectionTitle` |
| Loading row | 3 | Orders `CenteredRow`, Inbox `CenteredRow`, Order form `CenteredRow` |
| Search | 0 | none |
| Empty illustration | 0 | none |

### 6.6 Information hierarchy and density

- **Home** is too sparse: three large tiles for a daily operating tool.
- **Orders** is denser but flat: every order has the same weight, with no “new”, “overdue”, or “needs approval” emphasis beyond the status chip.
- **Products** is card-heavy: each product consumes ~108 dp of vertical space; a ledger row could fit 1.5× more.
- **Inbox** is close to the right density but lacks unread/AI/handoff signals.
- **Detail screens** stack cards with equal visual weight; the most important number (order total, stock, price) is not consistently the largest element.
- **Import** has a clear step model but inconsistent header and body widths.
- **Auth** is the most coherent area; it should become the reference for form rhythm.

### 6.7 Accessibility audit

| Issue | Evidence | Risk |
|---|---|---|
| 11 sp status/timestamp text | `labelSmall` usage | Hard to read at default and large font scales. |
| Color-only meaning | “Needs reply” red text, status pills | Colorblind users miss state. |
| Icon-only category chip | `ProductsBrowseScreen.kt` empty label | Ambiguous for sighted and screen-reader users. |
| Fixed text heights | 300 dp bubbles, 52 dp buttons, 210 dp drop zone | Clipping at 200% font scale. |
| Low-contrast outline | `#7A89A8` on white ~3.5:1 | Border-only affordances may disappear. |
| No heading semantics | plain `Text` titles | TalkBack navigation is flat. |
| No live region for errors | inline `Text` | Errors may not be announced. |
| No reduced-motion handling | shimmer, Crossfade | Vestibular discomfort. |
| RTL untested | `supportsRtl=true`, Arabic strings | Layout/icon mirroring issues. |
| Small touch targets | 2 dp badges? no, badges are not interactive; time buttons have 4 dp horizontal content padding | Time buttons may be hard to tap. |

## 7. Severity summary

### P0 — blocks coherence

1. Typography not wired; no shape system.
2. Two extended-color systems; dead hero palette.
3. Light/dark themes are different brands.
4. Header fragmentation across every flow.
5. IA: Home launcher + Dashboard placeholder + no Customers + Chats hidden.
6. Business creation not scrollable/IME-aware.

### P1 — visible quality problems

7. Status semantics (cancelled/inactive = danger, in-progress = AI violet).
8. Duplicated empty/error/loading states.
9. Button and badge shape inconsistency.
10. Price/action color conflation.
11. No search on any list.
12. No tablet/landscape layout.
13. No numeric typography.
14. Color-only state communication.

### P2 — polish and maintenance

15. Template artifacts (`colors.xml`, light-only `themes.xml`, stale comments).
16. Magic numbers and one-off spacings.
17. Limited icon set and misleading icons (Dashboard = calendar, Products = list).
18. No branded splash.
19. No motion spec.
20. No formal content/voice guide.

---

# Part 2 — Design direction

## 8. Design principles

1. **The ledger, not the dashboard.** Brandora is where a merchant runs a business. Show numbers, states, and next actions with the clarity of a well-kept ledger. A chart must answer a question; never add one for decoration.
2. **Ink on paper, with one colored moment.** Structure comes from type, rules, and tonal surfaces, not from shadows. Color is concentrated in a single brand header per flow and in tonal containers; the working surface stays calm.
3. **One next action.** Every screen has a single obvious primary action. Secondary and destructive actions recede.
4. **Density with air.** Business users need to scan many rows. Use compact rows, but protect them with consistent 8/16/24 rhythm and generous tap targets.
5. **State is part of the design.** Loading, empty, error, offline, partial, and success are designed states, not afterthoughts.
6. **Numbers are first-class.** Money, quantities, and counts use tabular figures, right alignment, and consistent currency formatting.
7. **Calm under pressure.** No shouting red, no bouncing motion, no confetti. Urgency is expressed by placement, labels, and one warm accent.
8. **Brandora is recognizable in grayscale.** The logo mark, the ink structure, the ledger rules, and the violet AI accent should identify the product even without color.

## 9. Brand identity

### 9.1 Brand idea

**“The calm ledger for growing merchants.”**

Brandora turns messy WhatsApp commerce into a clear operating record: products, orders, customers, and conversations in one place. The visual identity should feel like a trusted business tool: precise, warm, and quietly confident.

### 9.2 Brand attributes

| Attribute | Expression |
|---|---|
| Trustworthy | Brand Ink, stable layouts, no gimmicks. |
| Precise | Tabular numbers, aligned columns, 1 dp rules. |
| Warm | Paper-like off-white, Terracotta action accent, rounded-but-not-pill shapes. |
| Intelligent | Violet for AI, the `live` tone for live signals, never as decoration. |
| Merchant-first | Dense lists, quick actions, clear states. |

Terracotta is the single primary action color. Violet is reserved for AI and assisted states; the `live` tone is reserved for live signals. Raw Cyan (`#38BDF8`) is retained for the existing logo. None of these is promoted to a general-purpose button, link, or selected state.

### 9.3 Logo and mark

The existing mark is a stack of three organic strokes with a violet → navy → cyan gradient and a cyan four-point spark. It is distinctive and should be preserved.

**Usage rules**

- Use the gradient mark only on auth, splash, about, marketing surfaces, and the Home brand header.
- Use the monochrome mark (ink or white) in app chrome, empty states, and loading.
- Clear space: at least the height of the mark's shortest stroke on all sides.
- Minimum size: 24 dp for the monochrome mark, 96 dp for the full lockup.
- Do not place the gradient mark on a colored surface that competes with it.
- Do not recreate the logo's three-stop gradient in UI components. A separate two-stop terracotta wash is permitted only on the Home brand header (§14.2).

### 9.4 Brand voice

- Calm, direct, and practical.
- Sentence case for labels and titles.
- Verbs for actions: “Approve order”, “Add product”, “Send reply”.
- Numbers and currency formatted for the device locale.
- Errors say what happened and what to do next; never blame the user.
- No exclamation marks, no “Oops”, no playful filler in business-critical flows.

## 10. Color system

### 10.1 Palette strategy

The palette is built on three brand anchors and one neutral ink ramp:

- **Brandora Ink** — warm near-black. Structure and high-contrast text.
- **Brandora Terracotta** — the single action accent: primary buttons, links, selected states, and the Home gradient.
- **Brandora Violet** — AI, insight, and assisted states. Used sparingly.
- **Brandora Cyan** — raw `#38BDF8` retained for the existing logo. Live signals and data-viz highlights use the separate `live` semantic tone (`#0E7490` light / `#67E8F9` dark). Fill/dot only; never body text on light.
- **Paper** — warm off-white and tonal surfaces. Backgrounds and cards.

Semantic colors (success, warning, danger, info) are **state colors**, not brand colors. They appear in badges, banners, charts, and small indicators only.

The light theme is the reference. The dark theme is a tonal translation, not a different palette: the same terracotta hue becomes a light apricot for primary, violet becomes a light lavender, and surfaces become deep ink. The `live` tone stays a cyan spark.

> **Palette revision (2026-12-01; synchronized 2026-12-16).** The action accent moved from indigo to terracotta. `Color.kt` is authoritative: `primary` `#C2410C`, `primaryContainer` `#FFEDD5`, `onPrimaryContainer` `#431407`, `inversePrimary` `#FDBA74`, and the Home gradient `#C2410C → #9A3412`. The scheme tables in §10.3–§10.4 now mirror the implemented schemes; the navy/indigo values remain only in the historical audit in §3.

### 10.1.1 Color budget

Brandora is not a monochrome product. Color is allocated in four explicit tiers so that richness never becomes noise:

| Tier | Where | Limit |
|---|---|---|
| **Brand surface** | Home header (gradient), Dashboard header (solid), Import result header (solid) | One per screen. |
| **Tonal containers** | KPI cards, summary blocks, attention rows, AI bubbles | At most three visible at once. |
| **Semantic** | Status badges, banners, chart series, section dots | Only where the color carries meaning. |
| **Ink** | Everything else: lists, forms, details, tables | Default. |

The rules that keep this from regressing into the current state:

- A tonal container is a *background*, never a colored number. Figures stay `onSurface` (or `onPrimaryContainer` when they sit inside a brand header) so they remain legible and comparable.
- Do not tint more than three blocks on a screen. If four things are colored, three of them are decoration.
- The brand header is the only place where a large saturated fill is allowed.
- Everything tinted must still pass contrast at 4.5:1; tinted containers are never used behind long-form text.

### 10.2 Brand core (raw)

| Token | Hex | Use |
|---|---|---|
| `brand.ink` | `#140F0C` | Dark background, logo background, high-contrast ink |
| `brand.terracotta` | `#C2410C` | Primary light, action accent |
| `brand.terracottaDeep` | `#9A3412` | Home gradient end |
| `brand.violet` | `#5B3BB5` | AI/assisted accent, tertiary light |
| `brand.cyan` | `#38BDF8` | Logo spark and raw cyan token; the `live` tone uses its own accessible values (§10.5) |
| `brand.paper` | `#FAFAF9` | Light background |
| `brand.white` | `#FFFFFF` | Light surface |
| `brand.amber` | `#F59E0B` | Defined in `BrandPalette`; no verified UI usage yet |

`Amber` is present in the palette object but has no call sites; it is not part of the active UI palette until a use is approved. `Cyan` is also unreferenced from Kotlin: the logo vectors use `#38BDF8`, while live indicators use the `live` tone (`#0E7490` light / `#67E8F9` dark).

### 10.3 Light scheme (Material 3 roles)

| Role | Hex | Notes |
|---|---|---|
| `primary` | `#C2410C` | Terracotta; primary buttons, links, selected states |
| `onPrimary` | `#FFFFFF` | Text/icons on primary |
| `primaryContainer` | `#FFEDD5` | Selected indicators, tonal chips, KPI fills |
| `onPrimaryContainer` | `#431407` | |
| `inversePrimary` | `#FDBA74` | Snackbar action, inverse surfaces |
| `secondary` | `#57534E` | Secondary actions, metadata |
| `onSecondary` | `#FFFFFF` | |
| `secondaryContainer` | `#EDEBEA` | Filter chips, tonal buttons |
| `onSecondaryContainer` | `#1C1917` | |
| `tertiary` | `#5B3BB5` | AI and assisted experiences only |
| `onTertiary` | `#FFFFFF` | |
| `tertiaryContainer` | `#E9DDFF` | AI message bubbles, AI badges |
| `onTertiaryContainer` | `#250B52` | |
| `error` | `#B3261E` | Destructive actions, failures |
| `onError` | `#FFFFFF` | |
| `errorContainer` | `#F9DEDC` | Error banners |
| `onErrorContainer` | `#410E0B` | |
| `background` | `#FAFAF9` | Paper; app background |
| `onBackground` | `#1C1917` | |
| `surface` | `#FFFFFF` | Cards, sheets |
| `onSurface` | `#1C1917` | |
| `surfaceVariant` | `#EDEBEA` | Legacy; prefer container roles |
| `onSurfaceVariant` | `#57534E` | Secondary text, icons |
| `surfaceDim` | `#DDD9D6` | Dimmed background |
| `surfaceBright` | `#FDFCFB` | Highlighted surface |
| `surfaceContainerLowest` | `#FFFFFF` | |
| `surfaceContainerLow` | `#FAF9F8` | Inset panels, search |
| `surfaceContainer` | `#F5F3F1` | Summary cards |
| `surfaceContainerHigh` | `#EFECE9` | Pressed rows, skeletons |
| `surfaceContainerHighest` | `#E7E4E1` | Highest contrast container |
| `outline` | `#78716C` | Input borders, icons |
| `outlineVariant` | `#E7E5E4` | Dividers, card borders |
| `inverseSurface` | `#292524` | Snackbars |
| `inverseOnSurface` | `#F5F5F4` | |
| `scrim` | `#000000` | Modal scrim |
| `surfaceTint` | `transparent` | Flat surfaces; explicit container roles |

### 10.4 Dark scheme (Material 3 roles)

The dark scheme is a tonal translation of the light scheme: warm ink surfaces and a lighter Terracotta primary.

| Role | Hex | Notes |
|---|---|---|
| `primary` | `#FB923C` | Light Terracotta, not cyan |
| `onPrimary` | `#4A1D05` | |
| `primaryContainer` | `#9A3412` | |
| `onPrimaryContainer` | `#FFEDD5` | |
| `inversePrimary` | `#C2410C` | |
| `secondary` | `#D6D3D1` | |
| `onSecondary` | `#292524` | |
| `secondaryContainer` | `#44403C` | |
| `onSecondaryContainer` | `#EDEBEA` | |
| `tertiary` | `#CFBDFF` | AI and assisted experiences only |
| `onTertiary` | `#341E6B` | |
| `tertiaryContainer` | `#4A2F8F` | |
| `onTertiaryContainer` | `#E9DDFF` | |
| `error` | `#FFB4AB` | |
| `onError` | `#690005` | |
| `errorContainer` | `#93000A` | |
| `onErrorContainer` | `#FFDAD6` | |
| `background` | `#140F0C` | Brand Ink |
| `onBackground` | `#F5F0EC` | |
| `surface` | `#1A1411` | Warm dark surface |
| `onSurface` | `#F5F0EC` | |
| `surfaceVariant` | `#29221E` | Legacy; prefer containers |
| `onSurfaceVariant` | `#A8A29E` | |
| `surfaceDim` | `#140F0C` | |
| `surfaceBright` | `#3A322D` | |
| `surfaceContainerLowest` | `#0F0B09` | |
| `surfaceContainerLow` | `#17120F` | |
| `surfaceContainer` | `#1F1814` | |
| `surfaceContainerHigh` | `#29221E` | |
| `surfaceContainerHighest` | `#342B26` | |
| `outline` | `#8A817B` | |
| `outlineVariant` | `#3A322D` | |
| `inverseSurface` | `#E7E2DE` | |
| `inverseOnSurface` | `#292524` | |
| `scrim` | `#000000` | |
| `surfaceTint` | `transparent` | Flat surfaces; explicit container roles |

### 10.5 Semantic tones (extended)

Each tone has `content`, `container`, `onContainer`, and `border` roles. Components use the semantic roles, never raw hex.

| Tone | Light `content` | Light `container` | Light `onContainer` | Light `border` | Dark `content` | Dark `container` | Dark `onContainer` | Dark `border` | Use |
|---|---|---|---|---|---|---|---|---|---|
| `success` | `#046B4E` | `#D3F5E6` | `#046B4E` | `#046B4E` @ 24% | `#6EE7B7` | `#0B3B2E` | `#6EE7B7` | `#6EE7B7` @ 24% | Completed, paid, delivered |
| `warning` | `#8A4B00` | `#FFF1CC` | `#8A4B00` | `#8A4B00` @ 24% | `#FFC46B` | `#3D2A00` | `#FFC46B` | `#FFC46B` @ 24% | Pending approval, low stock, handoff needs attention |
| `danger` | `#B3261E` | `#F9DEDC` | `#B3261E` | `#B3261E` @ 24% | `#FFB4AB` | `#4A1512` | `#FFB4AB` | `#FFB4AB` @ 24% | Failed, rejected, destructive |
| `info` | `#3B5B7A` | `#E3EAF1` | `#3B5B7A` | `#3B5B7A` @ 24% | `#A9C2DB` | `#22313F` | `#A9C2DB` | `#A9C2DB` @ 24% | In progress, opportunity, neutral informational |
| `neutral` | `#57534E` | `#EDEBEA` | `#57534E` | `#57534E` @ 24% | `#A8A29E` | `#29221E` | `#A8A29E` | `#A8A29E` @ 24% | Inactive, cancelled, unknown, archived |
| `ai` | `#5B3BB5` | `#E9DDFF` | `#5B3BB5` | `#5B3BB5` @ 24% | `#CFBDFF` | `#33215F` | `#CFBDFF` | `#CFBDFF` @ 24% | AI active, AI identity, assisted states |
| `live` | `#0E7490` | `#CFFAFE` | `#0E7490` | `#0E7490` @ 24% | `#67E8F9` | `#0B3A44` | `#67E8F9` | `#67E8F9` @ 24% | Live connection, syncing, real-time dot |

`StatusStyle` does not override `onContainer` or `border`, so `onContainer` equals `content` and `border` is the default `content.copy(alpha = 0.24f)`. The border cells show the base content hex carrying 24% alpha.

**Important:** `live` is for a dot/indicator and chart highlight only. Never use cyan text on a light background.

### 10.6 Status mapping

| State | Tone | Rationale |
|---|---|---|
| Order pending approval | `warning` | Requires the merchant's action. |
| Order in progress | `info` | Active, not an error. |
| Order completed | `success` | Terminal positive. |
| Order cancelled | `neutral` | Normal terminal state, not a failure. |
| Order rejected | `danger` | Merchant declined; negative. |
| Product inactive | `neutral` | Lifecycle state. |
| Product not sellable | `warning` | Configuration issue. |
| Low stock | `warning` | Needs restock. |
| Out of stock | `danger` | Blocking. |
| Conversation needs reply | `warning` | Attention, not failure. |
| AI handed off | `warning` | Merchant attention required; the AI identity itself remains `ai`. |
| Wants to buy | `info` | Opportunity. |
| AI active | `ai` | Assisted. |
| Live/syncing | `live` | Real-time signal. |
| Import completed | `success` | |
| Import partial | `warning` | Completed with issues. |
| Import failed | `danger` | |

**AI and handoff:** AI identity and AI-active states use `ai`. A handoff that needs merchant attention uses `warning`; it is not an AI-active state.

### 10.7 Data visualization palette

| Role | Light | Dark |
|---|---|---|
| Series 1 (primary) | `#C2410C` | `#FB923C` |
| Series 2 (violet) | `#5B3BB5` | `#CFBDFF` |
| Series 3 (cyan) | `#0E7490` | `#67E8F9` |
| Series 4 (neutral) | `#78716C` | `#8A817B` |
| Grid | `#E7E5E4` at 1 dp | `#3A322D` at 1 dp |
| Positive | `#046B4E` | `#6EE7B7` |
| Negative | `#B3261E` | `#FFB4AB` |
| Tooltip surface | `#292524` | `#E7E2DE` |
| Tooltip content | `#F5F5F4` | `#292524` |

Rules:

- Use at most **three series** in one chart.
- Do not use semantic colors as series colors unless the series *is* a semantic category.
- Always pair color with a label, pattern, or direct value.
- No gradients in charts. No 3D. No donut charts with more than four slices.
- Prefer horizontal bars for ranked lists (top products, top customers).
- Use a single accent line for trends; use a neutral comparison line.
- Axis labels use `labelSmall`/`meta` at `onSurfaceVariant`; values use tabular figures.

### 10.8 Color rules

- **One accent per screen.** Primary is for actions, selection, and the single brand header; if a screen has a primary button, do not also use primary for prices, icons, and badges.
- **Violet and the `live` cyan tone are semantic, not accents.** Violet marks AI and assisted states. The `live` tone marks live signals and data-viz highlights; raw `BrandPalette.Cyan` is logo-only. Neither is a general-purpose button, link, or selected-state color.
- **Color is never the only signal.** Every status has a text label and, where useful, a dot/icon.
- **No raw hex in feature code.** All colors come from `MaterialTheme.colorScheme` or `BrandoraTheme.semantic`.
- **No arbitrary alpha-based text hierarchy.** Use `onSurface` / `onSurfaceVariant` roles. Reserve alpha for disabled states and scrims, except documented component-specific text alphas that pass contrast validation (for example, brand-header secondary text at 0.92).
- **Gradient is a single surface, not a style.** Only the Home brand header uses the terracotta wash; Dashboard uses solid `primary`. No gradient on buttons, cards, charts, or text.
- **Dark mode is not an inversion.** It is a tonal translation with the same hue family.

### 10.9 Contrast validation targets

All combinations below must be verified with a contrast checker before release:

- `onSurface` on `surface`, `surfaceContainerLow`, `surfaceContainer`.
- `onSurfaceVariant` on `background`, `surface`, `surfaceContainer`.
- `onPrimary` on `primary`; `primary` on `surface` for text links.
- Each semantic `content` on its `container` (target ≥ 4.5:1 for text, ≥ 3:1 for large text/icons).
- `outline` on `surface` (target ≥ 3:1 for UI boundaries).
- Chart series on `surface` (target ≥ 3:1 for graphical objects).
- Disabled content at 38% on disabled container at 12% (visual only; not a text-contrast requirement).

## 11. Typography

### 11.1 Families

| Role | Family | Weights | Rationale |
|---|---|---|---|
| Display / headline / title | **Manrope** | 600, 700 | Geometric, slightly rounded, matches the logo's curves; feels modern but businesslike. |
| Body / label / data | **Inter** | 400, 500, 600 | Excellent legibility at small sizes, tabular numerals, broad language support. |
| Arabic | **Noto Sans Arabic** (or IBM Plex Sans Arabic) | 400, 500, 600, 700 | Matches the x-height and weight of Inter; required for `values-ar`. |
| Code / SKU (optional) | **JetBrains Mono** | 500 | Only for SKUs and external keys; do not use for general UI. |

**Implementation note:** Fonts are approved and part of Phase 0. Bundle Manrope (600/700), Inter (400/500/600), and Noto Sans Arabic (400/500/600/700) as `res/font` resources, subset to Latin/Arabic to keep the APK small. Wire them through `BrandoraType` so no call site names a family. Do not fall back to `FontFamily.SansSerif` in shipped builds; that would erase the typographic identity the redesign depends on.

### 11.2 Type scale

| Token | Family | Weight | Size / line | Tracking | Use |
|---|---|---|---|---|---|
| `displayLarge` | Manrope | 700 | 57 / 64 | -0.5 | Marketing/rare |
| `displayMedium` | Manrope | 700 | 45 / 52 | -0.4 | Marketing/rare |
| `displaySmall` | Manrope | 700 | 36 / 44 | -0.3 | Large numeric hero |
| `headlineLarge` | Manrope | 700 | 32 / 40 | -0.4 | Screen hero |
| `headlineMedium` | Manrope | 700 | 28 / 36 | -0.3 | Root screen title |
| `headlineSmall` | Manrope | 600 | 24 / 32 | -0.2 | Section hero, auth title |
| `titleLarge` | Manrope | 600 | 22 / 28 | 0 | App bar, dialog title |
| `titleMedium` | Inter | 600 | 16 / 24 | +0.15 | Row title, card title |
| `titleSmall` | Inter | 600 | 14 / 20 | +0.1 | Subsection title |
| `bodyLarge` | Inter | 400 | 16 / 24 | +0.15 | Primary body |
| `bodyMedium` | Inter | 400 | 14 / 20 | +0.15 | Secondary body, chat |
| `bodySmall` | Inter | 400 | 12 / 16 | +0.2 | Metadata, helper |
| `labelLarge` | Inter | 600 | 14 / 20 | +0.1 | Buttons, tabs |
| `labelMedium` | Inter | 600 | 12 / 16 | +0.4 | Badges, chips |
| `labelSmall` | Inter | 600 | 11 / 16 | +0.5 | Timestamps, overlines (use sparingly) |
| `eyebrow` | Inter | 700 | 11 / 16 | +0.8 | Section overline, uppercase |
| `meta` | Inter | 500 | 12 / 16 | +0.2 | Secondary metadata |
| `moneyXL` | Inter | 700 | 32 / 36 | -0.5 | Hero total |
| `moneyL` | Inter | 700 | 24 / 28 | -0.3 | Summary total |
| `moneyM` | Inter | 600 | 18 / 24 | -0.1 | Card total, price |
| `moneyS` | Inter | 500 | 14 / 20 | 0 | Row amount |
| `code` | JetBrains Mono | 500 | 12 / 16 | +0.2 | SKU, external key |

### 11.3 Numeric rules

- All money, quantities, counts, and percentages use **tabular numerals** (`FontFeatureSettings("tnum")`).
- Right-align money in columns and rows; left-align quantities in forms.
- Format with the device locale and the order's currency code (e.g., `EGP 1,250.00`, not `1,250.00 EGP` unless the locale requires it).
- Use a non-breaking space between currency and amount.
- Do not use primary color for money; use `onSurface` and let size/weight create hierarchy.
- Negative amounts use a minus sign and `danger` only when the negative value is a problem (refund, loss); otherwise keep `onSurface`.

### 11.4 Usage rules

- **One `headlineMedium` per root screen.** Detail screens use `titleLarge` in the app bar and `headlineSmall` for the record name.
- **No `FontWeight` overrides at call sites.** If a weight is needed, add a token.
- **Body text never below 12 sp.** `labelSmall` 11 sp is reserved for timestamps and non-critical overlines, never for status or money.
- **Line length:** 45–75 characters for body; max content width 720 dp.
- **Truncation:** only for non-critical metadata; critical names/amounts wrap to two lines.
- **Uppercase** only for `eyebrow` and short codes; never for sentences.

### 11.5 Arabic and RTL

- Use Noto Sans Arabic for Arabic text; do not force Manrope/Inter on Arabic.
- Increase line height by ~10% for Arabic to accommodate diacritics and ascenders/descenders.
- Mirror layout, chevrons, back arrows, and progress direction.
- Keep numbers and currency LTR within RTL text using Unicode isolates.
- Test all screens at 200% font scale in Arabic.

## 12. Spacing and layout

### 12.1 Spacing scale

Base unit: **4 dp**. Preferred rhythm: **8 dp**.

| Token | Value | Use |
|---|---|---|
| `space.0` | 0 | — |
| `space.1` | 2 | Hairline gaps, icon optical alignment |
| `space.2` | 4 | Tight inline gap |
| `space.3` | 8 | Inline gap, icon-to-label |
| `space.4` | 12 | Compact block gap, row internal |
| `space.5` | 16 | Default gutter, card padding |
| `space.6` | 20 | Large card padding |
| `space.7` | 24 | Section gap, auth gutter |
| `space.8` | 32 | Major section gap |
| `space.9` | 40 | Page top/bottom |
| `space.10` | 48 | Empty state, hero |
| `space.11` | 64 | Large hero |
| `space.12` | 80 | Bottom nav clearance |

### 12.2 Layout rules

- **Phone gutter:** 16 dp. **Auth/form gutter:** 24 dp. **Tablet gutter:** 24 dp.
- **Content max width:** 720 dp. **Form max width:** 560 dp. **Dialog max width:** 560 dp. **Bottom sheet max width:** 640 dp.
- **Section gap:** 24 dp. **Block gap:** 16 dp. **Inline gap:** 8 dp. **Tight gap:** 4 dp.
- **List row:** min height 72 dp; horizontal padding 16 dp; divider inset 72 dp (or full-width for grouped lists).
- **Card padding:** 16 dp; summary card 20 dp.
- **Bottom content padding:** 24 dp + navigation bar inset; add 80 dp when a FAB is present.
- **Minimum touch target:** 48×48 dp, even if the visual is smaller.
- **Vertical rhythm:** use `Arrangement.spacedBy(16.dp)` for cards, `spacedBy(8.dp)` for inline groups; avoid one-off 10/12/14 dp gaps.

### 12.3 Responsive breakpoints

| Width | Layout |
|---|---|
| `< 600 dp` | Single pane, bottom navigation, 16 dp gutter. |
| `600–839 dp` | Navigation rail, single pane, 24 dp gutter, content max 720 dp. |
| `≥ 840 dp` | Two-pane list/detail where the flow supports it (Orders, Products, Customers, Chats). |
| `≥ 1200 dp` | Two-pane + optional supporting pane (customer/order context). |

Use `WindowSizeClass` rather than raw `LocalConfiguration.screenWidthDp` where possible.

## 13. Shape system

| Token | Value | Use |
|---|---|---|
| `shape.none` | 0 | Tables, full-bleed sections |
| `shape.xs` | 4 | Skeleton bars, tiny tags |
| `shape.sm` | 8 | Chips, thumbnails, tags |
| `shape.md` | 12 | Buttons, text fields, cards, banners |
| `shape.lg` | 16 | Summary cards, FAB, feature tiles |
| `shape.xl` | 24 | Dialogs, bottom sheet top corners |
| `shape.full` | 999 | Status badges, avatars, progress dots |

Rules:

- **Buttons are 12 dp, not pills.** This is a deliberate “ledger” signal and separates Brandora from generic Material demos.
- **Status badges are pills** (full) so they read as labels, not buttons.
- **Cards are 12 dp** with a 1 dp outline; no 20 dp one-offs.
- **Bottom sheets:** 24 dp top corners only.
- **Dialogs:** 24 dp all corners.
- **Images:** 8 dp; product thumbnails 8 dp; avatars full.
- **Never nest a 16 dp card inside a 12 dp card**; use a tonal container and a divider instead.

## 14. Elevation and surface hierarchy

Brandora is a **flat, tonal** system with one colored tier. Elevation is communicated by surface color and 1 dp rules, not by shadows.

### 14.1 Surface levels

| Level | Surface role | Use | Shadow |
|---|---|---|---|
| 0 | `background` | App canvas | none |
| 1 | `surface` | Content cards, sheets | none |
| 2 | `surfaceContainerLow` | Inset panels, search, secondary cards | none |
| 3 | `surfaceContainer` | Summary cards, selected rows | none |
| 4 | `surfaceContainerHigh` | Pressed rows, skeletons | none |
| 5 | `surfaceContainerHighest` | Highest contrast chips/containers | none |

- **Cards:** `surface` + 1 dp `outlineVariant`, `elevation = 0.dp`.
- **Interactive cards:** same, with a ripple and a chevron if navigation is implied.
- **Selected list row:** `surfaceContainer` + 3 dp primary start bar (optional) or `primaryContainer` at 40%.
- **FAB:** `primaryContainer` or `primary`, `shape.lg`, shadow 3 dp (the only persistent shadow).
- **Bottom sheet:** `surfaceContainerLow`, 24 dp top corners, scrim 32%.
- **Dialog:** `surfaceContainerHigh`, 24 dp, shadow 3 dp.
- **Snackbar:** `inverseSurface`, 12 dp, shadow 2 dp.
- **App bar:** `surface`, no shadow; 1 dp `outlineVariant` bottom border when content scrolls under it.
- **Disable tonal elevation tint:** set `surfaceTint = Color.Transparent` on custom surfaces; use explicit container roles.

### 14.2 Colored surfaces

Three color treatments sit above the paper layer.

**Brand header** (`BrandoraBrandHeader`)

| Property | Light | Dark |
|---|---|---|
| Fill | Home: `#C2410C → #9A3412` gradient; Dashboard/import: solid `primary` `#C2410C` | Home: `#29201B → #3A2519` gradient; Dashboard/import: `surfaceContainerHigh` `#29221E` |
| Content | `onPrimary` | `onSurface` |
| Shape | 24 dp bottom corners | 24 dp bottom corners |
| Extent | 120–180 dp tall; status bar inset included | same |
| Allowed on | Home, Dashboard, Import result. Auth uses `AuthBrandHeader` on `background`; Splash uses the window background resource. | same |
| Forbidden on | Lists, details, forms, chat, settings | same |

Home is the only screen with the gradient; Dashboard and the import result use the solid fill.

**Home hero gradient (the only gradient in the product)**

- Two stops only: `#C2410C` → `#9A3412`, at 135°.
- Applied to the Home brand header background. Nothing else.
- Content is `onPrimary` in light and `onSurface` in dark; verify 4.5:1 at the lightest point.
- In dark mode, the gradient is replaced by `#29201B` → `#3A2519` so the header stays a surface, not a glow.
- No third stop, no cyan, no animation, no mesh.

**Tonal KPI and summary cards**

- Neutral KPI: `primaryContainer` fill, `onPrimaryContainer` value, `onPrimaryContainer` at 70% for the label.
- Attention KPI: `warningContainer` + `onWarningContainer`.
- Positive KPI: `successContainer` + `onSuccessContainer`.
- AI insight: `tertiaryContainer` + `onTertiaryContainer` with an `AI` label.
- These are surfaces, not badges: 16 dp radius, 16 dp padding, no border, no shadow.
- Maximum three per screen, and never two of the same tone adjacent.

## 15. Iconography

- **Style:** rounded, 24 dp, 2 dp stroke, optical alignment to the text baseline.
- **Sizes:** 20 dp inline, 24 dp default, 32 dp empty-state accent, 48 dp feature.
- **Color:** `onSurfaceVariant` by default; `primary` for selected/active; semantic tone for status; never decorative multicolor.
- **Icons must have labels** unless they are universally understood (back, close, search, overflow). Icon-only buttons need `contentDescription`.
- **Bottom-bar icons (four destinations):**
  - Home: `Home` (outlined/filled pair).
  - Orders: `ReceiptLong`.
  - Products: `Inventory2`.
  - Dashboard: `InsertChartOutlined` / `BarChart` — a chart, never a calendar.
- **Secondary-surface icons (in content, not in the bar):**
  - Customers: `People` — used in Home shortcuts, order detail, and Dashboard.
  - Chats: `ChatBubbleOutline` / `Forum` — used in the Home header (with attention dot), Home chat preview, and order detail.
- **Avoid misleading metaphors:** do not use a calendar for Dashboard, a generic list for Products, or a dashboard tile for Home.
- **APK note:** `material-icons-extended` is heavy. Add only the icons needed, or use a small custom vector set. Keep the current hand-drawn upload glyph only if it matches the 2 dp stroke system; otherwise replace it with a standard upload icon.

## 16. Components

### 16.1 Component index

| Component | Replaces |
|---|---|
| `BrandoraBottomBar` / `BrandoraNavRail` | `AppBottomBar` |
| `BrandoraBrandHeader` | Filled navy brand headers (pre-revision) |
| `BrandoraTopBar` | `TopAppBar` |
| `BrandoraScreenHeader` | Plain large titles |
| `BrandoraSectionHeader` | `SectionHeader`, `SectionTitle` |
| `BrandoraCard` | Raw `Card` + literal shapes |
| `BrandoraLedgerRow` | `OrderRow`, `ConversationRow`, product cards |
| `BrandoraStatusBadge` | `StatusBadge`, `OrderStatusChip`, `LowStockBadge` |
| `BrandoraChip` | `FilterChip` with ad-hoc shapes |
| `BrandoraButton` / `BrandoraTextButton` | Raw `Button`/`TextButton` |
| `BrandoraTextField` | `Field`, raw `OutlinedTextField` |
| `BrandoraSearchField` | none |
| `BrandoraMoney` | ad-hoc price/total `Text` |
| `BrandoraAvatar` | `CustomerAvatar` |
| `BrandoraEmptyState` | 4+ copies |
| `BrandoraErrorState` / `BrandoraErrorBanner` | 6+ copies |
| `BrandoraLoadingList` / `BrandoraSkeleton` | `ProductCardSkeleton` + spinners |
| `BrandoraSnackbar` | raw `SnackbarHost` |
| `BrandoraDialog` / `BrandoraBottomSheet` | raw `AlertDialog` / `ModalBottomSheet` |
| `BrandoraStepper` / `BrandoraProgressSteps` | import progress |
| `BrandoraDataTable` | import preview/validation tables |

### 16.2 Navigation bar and rail

**Bottom bar**

- Height: 80 dp + navigation bar inset.
- **Four destinations: Home, Orders, Products, Dashboard.** Labels always visible.
- Secondary surfaces (Chats, Customers, Settings, Import, Working hours) are full-screen destinations without a bar; they are reached from Home, from the header chat action, or from cross-links.
- Active indicator: 64×32 dp pill, `primaryContainer`; active icon `onPrimaryContainer`; label `labelMedium`.
- Inactive: `onSurfaceVariant`; no indicator.
- Top border: 1 dp `outlineVariant`; no shadow.
- Hide on detail, editor, chat, customers, import, auth, and full-screen forms. Show on the four root destinations only.
- Do not use a global mutable state for visibility; derive it from the navigation graph and a per-graph `hideBottomBar` flag.

**Navigation rail (≥600 dp)**

- Width: 80 dp; icon + label; active indicator 56×32 dp.
- Same destinations and colors as the bottom bar.
- Optional FAB at the top for “Add”.

### 16.3 Headers

There are exactly four header components. A screen picks one; it never composes two.

**`BrandoraBrandHeader` (Home, Dashboard, Import result)**

- Fill: solid `primary` in light and `surfaceContainerHigh` in dark, or the Home gradient (§14.2). 24 dp bottom corners.
- Height: 120 dp (compact) / 180 dp (Home with summary) plus status bar inset.
- Content role: `onPrimary` in light, `onSurface` in dark.
- Eyebrow: `eyebrow` at 0.92 alpha of the content role (“Monday, 28 November”).
- Title: `headlineMedium` at the full content role.
- Supporting line: `bodyMedium` at 0.92 alpha of the content role.
- Trailing actions: icon buttons, 48 dp, content role; optional attention dot (`warning` tone).
- Content padding: 20 dp horizontal, 16 dp bottom.
- No elevation, no shadow; the corner radius is the only shape cue.

**`BrandoraTopBar` (detail/modal screens)**

- Height: 64 dp + status bar inset.
- Container: `surface`; 1 dp bottom border only when scrolled.
- Leading: back/close, 48 dp target, 24 dp icon.
- Title: `titleLarge`, single line, ellipsis.
- Optional subtitle: `meta` or `bodySmall` `onSurfaceVariant`.
- Actions: up to 2 icon buttons + overflow; 48 dp targets.
- No filled navy background; no 24 dp bottom corners.

**`BrandoraScreenHeader` (Orders, Products, Customers, Chats)**

- 24 dp top (after status bar), 16 dp horizontal, 16 dp bottom.
- Title: `headlineMedium`, `onBackground`.
- Supporting line: `bodyMedium`, `onSurfaceVariant`.
- Optional trailing action (e.g., business switcher, settings) as a 48 dp icon button.
- Optional eyebrow above the title (`eyebrow`, primary) for context (“Orders”, “Catalog”).
- No card, no background fill.

**`BrandoraProcessHeader` (import flow)**

- `surface` background, 1 dp bottom border.
- Back button + “Step X of 5” (`labelLarge`, primary) + title (`titleLarge`) + optional subtitle (`bodyMedium`).
- Segmented progress: 5 segments, 4 dp height, 4 dp gap, `primary` for completed, `surfaceContainerHighest` for remaining.
- Same component on all five import screens.

### 16.4 Buttons

| Variant | Height | Shape | Container | Content | Use |
|---|---|---|---|---|---|
| Primary | 48 dp | 12 dp | `primary` | `onPrimary`, `labelLarge` | One per screen |
| Secondary | 48 dp | 12 dp | `secondaryContainer` | `onSecondaryContainer` | Supporting action |
| Outlined | 48 dp | 12 dp | transparent, 1 dp `outline` | `primary` | Alternative action |
| Text | 40 dp | 8 dp | transparent | `primary` | Inline/tertiary |
| Destructive | 48 dp | 12 dp | `error` | `onError` | Confirm destructive |
| Destructive text | 40 dp | 8 dp | transparent | `error` | Deactivate/delete entry point |
| Icon | 48 dp | full | transparent | `onSurfaceVariant` | Toolbar/row action |

Rules:

- Horizontal padding: 24 dp; icon 18 dp with 8 dp gap.
- Loading: 16 dp spinner + label, keep the button width stable; disable interactions.
- Disabled: content 38%, container 12%.
- Do not use 52 dp heights; 48 dp is the standard. Use 56 dp only for a full-width form submit on auth/onboarding.
- Do not use `FilledTonalButton` and `Button` for the same hierarchy on one screen.

### 16.5 Text fields

- `OutlinedTextField`, 56 dp min height, 12 dp shape, 16 dp horizontal padding.
- Label: `bodySmall` or floating label; helper: `bodySmall` `onSurfaceVariant`; error: `bodySmall` `error`.
- Reserve a 20 dp supporting-text slot in forms to prevent layout jumps (the auth screens already do this with a non-breaking space; formalize it).
- Error state: 1 dp `error` border + error icon + message; do not rely on red alone.
- Required fields: mark with “Required” in the label or helper, not an asterisk alone.
- Numeric fields: `KeyboardType.Decimal` / `Number`, tabular text, right-aligned only for money.
- Password: visibility toggle with `contentDescription`; autofill content types.
- Multiline: min 3 lines for notes/descriptions; max 6 before scroll.

### 16.6 Search

- Height 48 dp, 12 dp shape, `surfaceContainerLow`, 1 dp `outlineVariant`.
- Leading search icon 20 dp, placeholder `bodyMedium` `onSurfaceVariant`, clear button 18 dp.
- Debounce 250–300 ms; show a subtle inline progress indicator while searching.
- Persist the query when navigating to detail and back.
- Empty search results use a distinct empty state: “No products match ‘x’” + “Clear search”.

### 16.7 Cards and ledger rows

**`BrandoraCard`**

- 12 dp radius, `surface`, 1 dp `outlineVariant`, 16 dp padding, no shadow.
- Title `titleMedium`, body `bodyMedium`, meta `meta`.
- Interactive: ripple + optional chevron; do not put a chevron on non-interactive cards.
- Summary variant: `surfaceContainerLow`, 16 dp radius, 20 dp padding, label `eyebrow`, value `moneyL`.

**`BrandoraLedgerRow`**

- Min height 72 dp; 16 dp horizontal; leading 40 dp (avatar/icon/thumbnail); 12 dp gap.
- Title `titleMedium` 600, max 1 line.
- Secondary line `bodySmall` `onSurfaceVariant`, max 1 line.
- Trailing: primary value `moneyS`/`labelMedium` + optional chevron; right-aligned.
- Optional leading status dot 8 dp or trailing badge.
- Divider 1 dp `outlineVariant`, inset 72 dp (or full width for grouped rows).
- Pressed: `surfaceContainerHigh`; selected: `surfaceContainer`.
- Use for Orders, Products, Customers, and Conversations. Product rows may use a 48 dp thumbnail instead of 84 dp cards.

### 16.8 Status badges, chips, tags

**Status badge**

- Height 24 dp; pill (full); padding 8 dp horizontal, 4 dp vertical.
- Text `labelMedium` 600; optional 6 dp dot; optional 14 dp icon.
- Variants: success, warning, danger, info, neutral, ai, live.
- Always include a text label; never color-only.
- Do not put a badge on a colored header; if the header is dark, use an inverse/tonal variant with verified contrast.

**Chip**

- Height 32 dp; 8 dp radius; 1 dp `outline`; label `labelLarge`.
- Selected: `secondaryContainer`, no outline, check icon 18 dp.
- Filter chips scroll horizontally on phone; wrap with `FlowRow` only for category management, not for primary filters.
- Never use an empty-label chip. If space is tight, use an icon button with a content description.

**Tag / code**

- 8 dp radius, `surfaceContainerHigh`, `code` or `labelSmall`, 4/8 dp padding.
- Use for SKU, external key, order number.

### 16.9 Money and numeric data

- `BrandoraMoney(amount, currency, style)`:
  - `moneyXL` for hero totals, `moneyL` for summary totals, `moneyM` for card/row prices, `moneyS` for dense rows.
  - Tabular numerals; currency code in `labelSmall` `onSurfaceVariant` if the amount is large, otherwise inline with a non-breaking space.
  - Right-aligned in lists and totals; left-aligned in forms.
  - Negative/refund values use `danger` only when the value represents a loss; otherwise `onSurface`.
- `BrandoraQuantity`: tabular, `titleMedium`; low stock uses `warning`, out of stock uses `danger`, untracked uses `onSurfaceVariant` + “Untracked”.
- `BrandoraDelta`: arrow + percentage, `labelSmall`, success/danger; include “vs last week” in `meta`.

### 16.10 Avatars

- Sizes: 32 dp (dense list), 40 dp (default row), 48 dp (header), 72 dp (profile).
- Circle; initials `labelLarge` 600; fallback person icon.
- Background: deterministic tone from a 6-color set of `primaryContainer`, `secondaryContainer`, `tertiaryContainer`, `surfaceContainerHigh` + matching `on*` content. Do not generate random rainbow colors.
- Content description: customer name or “Customer”.

### 16.11 Feedback: banners, snackbars, dialogs, sheets

**Inline banner**

- 12 dp radius, 12/16 dp padding, 20 dp icon, `bodyMedium`, optional text button.
- Tones: error (blocking), warning (attention), info (neutral), success (confirmation), ai (assisted).
- Use for recoverable errors, review warnings, handoff, and partial success.
- Do not use a banner for transient success; use a snackbar.

**Snackbar**

- `inverseSurface`, `inverseOnSurface`, 12 dp, 16 dp padding, action `inversePrimary`.
- Max 2 lines; one action; dismiss after 4–6 s; persist for errors with an action.
- Use for: saved, sent, copied, undo, retry.

**Dialog**

- 24 dp radius, `surfaceContainerHigh`, 24 dp padding, max width 560 dp.
- Title `titleLarge`, body `bodyMedium`, actions right-aligned with 8 dp gap.
- Destructive confirm: title states the action, body states the consequence, confirm button uses the verb (“Deactivate”, “Delete”), cancel is `TextButton`.
- Do not use a dialog for a long form; use a bottom sheet or screen.

**Bottom sheet**

- 24 dp top corners, `surfaceContainerLow`, drag handle 32×4 dp, title `titleLarge`, content 16 dp.
- Rows: 56 dp min, 16 dp horizontal, leading icon 24 dp, label `bodyLarge`, optional trailing chevron.
- Use for: add menu, category management, customer profile, filters.
- `skipPartiallyExpanded` only when content is long; otherwise allow half-expand.

### 16.12 Loading skeletons

- Base `surfaceContainerHigh`; highlight `surfaceContainerHighest`; 1.4 s pulse; 8 dp radius (match final shape).
- Skeleton shapes mirror the final layout: row = 40 dp leading circle + two text bars; card = image block + 3 bars.
- Show 4–6 rows on first load; do not show a full-screen spinner if the layout is known.
- Respect reduced motion: static placeholder instead of shimmer.
- Inline actions use a 16 dp spinner inside the button, not a full-screen overlay.

### 16.13 Empty states

Anatomy:

1. 64 dp tonal circle with a 32 dp icon (`onSurfaceVariant`).
2. Title `titleMedium` (what is empty).
3. Body `bodyMedium` `onSurfaceVariant` (why / what to do).
4. Optional primary action (48 dp) and secondary text action.
5. Min height 280 dp; center; max width 320 dp; 24 dp padding.

Variants:

- **First-run:** “No products yet” + “Import your catalog or add your first product.” + primary “Add product”, secondary “Import”.
- **No results:** “No products match ‘x’” + “Try a different search or clear filters.” + “Clear search”.
- **Filtered empty:** “No orders in this status” + “Try another filter.” + “Show all”.
- **Error-empty:** use the error state, not the empty state.

### 16.14 Error states

- **Inline banner:** recoverable errors that do not replace content (refresh failed, action failed). Message + Retry.
- **Full-screen error:** initial load failed and no cached content. Icon, title, body, primary Retry, secondary “Go back”.
- **Field error:** inline under the field; reserve space; announce with `liveRegion`.
- **Snackbar:** transient action failure with Retry; keep the user's input.
- Copy pattern: “We couldn't load your orders.” + “Check your connection and try again.” + Retry.
- Never show raw exception text or HTTP codes.

### 16.15 Success states

- **Snackbar:** “Order approved.” with optional “View”.
- **Inline banner:** partial success (“Imported 42 products. 3 rows need attention.”).
- **Result screen:** multi-step import with counts and next actions.
- No confetti, no full-screen celebration for routine actions.
- Use `success` tone + check icon; keep the copy factual.

### 16.16 Steppers and progress

- Quantity stepper: 40 dp height, 8 dp radius, 40 dp minus/plus targets, value `titleMedium` tabular, min 0, max per business rule.
- Import progress: 5 segments, 4 dp height, 4 dp gap, `primary` completed, `surfaceContainerHighest` remaining; label “Step 2 of 5” `labelLarge`.
- Linear progress for file analysis; 4 dp height, rounded; no percentage unless known.

### 16.17 Tables (import preview/validation)

- Header: `labelSmall` uppercase `onSurfaceVariant`, 48 dp row.
- Body rows: 48–56 dp, 1 dp `outlineVariant` dividers, no zebra striping.
- Sticky first column (product name) on horizontal scroll.
- Numeric columns right-aligned, tabular.
- Row error: 3 dp `danger` start bar + inline error text; do not color the whole row.
- On phone, collapse to stacked key/value cards; do not force a 6-column table into 360 dp.

## 17. Navigation and screen layout

### 17.1 Proposed information architecture

Replace the current Home/Dashboard split with two distinct overviews and two working lists:

| Tab | Question it answers | Replaces |
|---|---|---|
| **Home** | “What needs my attention today?” | Home launcher grid |
| **Orders** | “What am I fulfilling?” | Orders |
| **Products** | “What do I sell?” | Products |
| **Dashboard** | “How is the business performing?” | Dashboard placeholder |

Two business objects live one level deeper, because they are reached *through* the daily flow rather than browsed independently:

| Surface | Reached from | Replaces |
|---|---|---|
| **Chats** | Home header chat icon (attention dot), Home chat preview, Order detail, Customer detail | Inbox/Chat via Home card |
| **Customers** | Home shortcut, Order detail, Chat detail, Dashboard (v2) | Missing |

Move **Import**, **Working hours**, **Business profile**, and **Sign out** into:
- Home shortcuts (Import, Working hours).
- Home top-bar business switcher/menu (profile, settings, sign out).

**Why Chats is not a tab.** The audit found Chats to be the core daily workflow, so removing it from the bar is a real trade-off. It is mitigated by making Chats reachable in one tap from Home in three places — header icon with attention dot, needs-attention row, and a chat preview — plus from every order and customer. If usage later shows Chats is opened more often than Dashboard, swap the two; the four-slot layout makes that a one-line change.

This gives the merchant a stable mental model: **Home → Orders / Products / Dashboard**, with **Chats and Customers** as the objects those flows point at. Cross-links:
- Order → customer profile, source chat.
- Customer → orders, chats.
- Chat → customer profile, create order.
- Product → variants, inventory.
- Dashboard → top products, top customers, low stock (v2).

### 17.2 Navigation rules

- Bottom bar visible only on the four root destinations: Home, Orders, Products, Dashboard.
- Hide on detail, editor, chat, customers, import, auth, working hours, and full-screen forms.
- Chats and Customers are secondary roots: they open full-screen, keep their own back stack, and return to the screen that opened them.
- Back from a detail returns to the list with scroll position preserved.
- Back from a root tab returns to Home; back from Home exits (standard Android behavior).
- Use predictive back where supported; do not intercept back to show a custom animation.
- Preserve tab state with `saveState`/`restoreState`; do not duplicate tab destinations.
- Deep links: order detail, chat, product detail, customer profile.
- Avoid a global `LocalBottomBarVisible` mutable state; encode visibility in the destination/graph.

### 17.3 Header rules

| Screen type | Header |
|---|---|
| Home | `BrandoraBrandHeader` (gradient, greeting, today summary) |
| Dashboard | `BrandoraBrandHeader` (solid `primary`, refresh action; period selector in v2) |
| Orders, Products | `BrandoraScreenHeader` (large title, no back, trailing search) |
| Customers, Chats | `BrandoraScreenHeader` (large title, back, trailing search) |
| Detail | `BrandoraTopBar` (back, title, actions) |
| Editor/form | `BrandoraTopBar` (close/back, title, Save action) + sticky bottom action bar |
| Modal/sheet | Drag handle + `titleLarge` |
| Import step | `BrandoraProcessHeader` (back, step, title, segmented progress) |
| Import result | `BrandoraBrandHeader` (compact, success or partial tone) |
| Auth | Centered `AuthBrandHeader` logo on `background`; no brand-header fill |
| Splash | Window background resource; no `BrandoraBrandHeader` |
| Onboarding | `BrandoraScreenHeader` or process header; no back if it is the first step |

Rules:

- **Exactly one brand header per flow.** Home and Dashboard each have one; no screen below them does.
- A filled primary header is allowed only on the surfaces listed above. Lists, details, forms, chat, and settings use paper headers.
- Never stack a `BrandoraBrandHeader` above a `BrandoraTopBar`.
- Onboarding may use a compact `primaryContainer` strip with `onPrimaryContainer`, not a full gradient header.
- The header is a surface, not an action: do not put the screen's primary button inside it except on Home, where the shortcut row sits below the fold line.

### 17.4 Screen blueprints

**Search caveat.** No list endpoint accepts a query today. Until a `q` parameter exists, search filters only the loaded pages and the UI must say so (“Search loaded orders”), never imply full-catalog search. See §26.3.

#### Home

Home is the operating surface: what needs attention in the next hour.

1. `BrandoraBrandHeader` with the terracotta gradient: eyebrow date, “Good morning, {business}”, supporting line stating the single most urgent fact (“3 orders need approval”), trailing chat icon with attention dot and settings icon.
2. **Today strip** inside the header: orders awaiting approval, open chats, customers, separated by 1 dp `onPrimary` 20% rules. Counts use `titleLarge`. Sales joins this strip only when the analytics endpoint exists (§26.3). This is the screen's one saturated moment.
3. **Needs attention** (max 4): pending approvals, out-of-stock products (from loaded pages until a stock filter exists), chats needing reply. Each row is a tonal surface (`warningContainer` / `dangerContainer`) with a tone dot, label, count, and chevron.
4. **Shortcuts**: a 2-up pair of tonal cards — Chats (open count) and Customers (total) — followed by a compact row of text buttons: Import products, Add product, Working hours. No 2×2 grid of square tiles. *(Phase 2 parked the Customers card; see §24.)*
5. **Chat preview**: the top 3 conversations with `needsOwnerReply` or purchase intent from the first page, with “Open all chats”.
6. **Recent activity**: last 5 orders as `BrandoraLedgerRow`; “View all”.
7. Empty/first-run: a single onboarding card with “Import your catalog” and “Add a product”; no fake data, no fake numbers.

#### Dashboard

Dashboard answers “how is the business doing?” over a chosen period. It is not a second Home. **Shipped 2026-12-01** against the analytics endpoint; the Phase 2 counts snapshot is gone.

1. `BrandoraBrandHeader` solid `primary`: title “Dashboard”, supporting “How your business is performing”, trailing refresh action that becomes a spinner while refreshing. Home keeps the only gradient.
2. **Range selector** on paper: `BrandoraChip` row (Today / 7 days / 30 days / 12 months), with a compact trailing spinner while a new range loads.
3. **Revenue hero** (`RevenueTrendCard`): revenue, a localized previous-period delta, a this/previous legend, and a two-series line chart. The chart mirrors its time axis in RTL and uses a neutral dashed previous series.
4. **Summary** (`BrandoraCard`): Orders, Avg. order value, and Units sold as ledger rows with tabular figures and localized deltas. “View orders”.
5. **Top products** as `BrandoraLedgerRow`s: rank badge, units/share subtitle, tabular revenue. “View products”.
6. **States:** dashboard skeleton on first load; `BrandoraErrorState` with retry when the first load fails; `BrandoraErrorBanner` over stale data on a failed refresh; `BrandoraEmptyState` with “View orders” for a zero-sales period.
7. No chat shortcut. The surface answers “how is the business doing?”; Chats stays on Home.

Rules:

- Do not compute revenue by paging every order. It is O(n) requests, breaks on large catalogs, and sums currency strings.
- Never render a fake baseline or a zero-filled chart. If a period has no data, show the empty state.
- Aggregates need a per-business currency; `order.currency` alone cannot label a total. The dashboard endpoint now supplies one.

#### Orders

1. Screen header: “Orders” + supporting “From your WhatsApp chats”; trailing search icon.
2. Search field (expandable) + filter chips: All, Pending, In progress, Completed, Cancelled.
3. Optional “Needs approval” count badge in the header.
4. List of `BrandoraLedgerRow`: customer, status badge, item count, date, total; low-stock indicator.
5. Pull-to-refresh; pagination footer; empty/error states.
6. FAB not needed; creation happens from a chat.

#### Order detail

1. `BrandoraTopBar`: back, “Order #…” + status badge in the subtitle slot, overflow (open chat, copy phone, cancel).
2. Summary block: customer, total `moneyL`, created date, source chat link.
3. Review banner if `requiresReview`; action error banner if an action failed.
4. Items list (ledger rows or compact cards) with quantity, unit price, line total.
5. Notes, totals, timeline.
6. Sticky action bar: Reject (outlined) + Approve (primary); labels state the verb; loading state per button.

#### Products

1. Screen header: “Products” + count; trailing search, filter.
2. Search + category chips (horizontal scroll); “Manage categories” as an overflow action, not an empty chip.
3. List of `BrandoraLedgerRow`: 48 dp thumbnail, name, price, stock/status badge.
4. FAB “Add product” (primary).
5. Empty state with “Add product” + “Import”.
6. Product detail: top bar (back, edit, overflow); image gallery; name, price, status; details; variants; inventory link.
7. Editor: sections (Details, Pricing, Category, Options), sticky Save/Cancel bar, inline errors, discard confirmation.

#### Customers

**Parked in Phase 2** (see §24): implemented in `feature/customers`, not registered in navigation. The blueprint below is the target for when the backend adds notes, order history, and search.

A secondary surface, opened from Home, order detail, chat detail, or Dashboard.

1. Screen header: “Customers” + count; back; search.
2. List rows: avatar, name, phone, last order date, lifetime value. No tags in v1.
3. Empty state: “No customers yet” + “Customers appear here after their first chat or order.”
4. Detail: top bar (back, overflow); profile header (avatar, name, phone, WhatsApp action). `CustomerDto` returns only id, name, phone, and timestamps today, so v1 shows **contact info and created date**. Order count, lifetime value, and last order are added once a customer-orders endpoint exists — do not page every order to compute them.
5. **Notes**: free text, explicitly saved, with a “Saved” confirmation and an unsaved-changes guard. `CustomerDto` has no `notes` field, so this needs a backend PATCH (recommended) or local-only storage as a fallback, clearly labeled “Saved on this device”.
6. Sections for Orders and Chats appear when their endpoints exist; until then, link to the filtered list.
7. No customer creation form, tags, segments, or custom fields in v1. Customers come from conversations and orders.

#### Chats

A secondary surface, opened from Home (header icon, attention row, or preview), an order, or a customer.

1. Screen header: “Chats” + “Your WhatsApp customers”; back; search; filter chips Open/Closed/All.
2. List rows: avatar, name, last message preview, time, needs-reply dot, AI/handoff badge, purchase-intent badge.
3. Empty state: “No conversations yet” + “When a customer messages your WhatsApp, the chat appears here.”
4. Chat detail: top bar with avatar/name/phone, AI toggle in overflow or customer sheet; banners (handoff, wants to buy); messages; composer.
5. Message bubbles: customer `surfaceContainerLow` + outline; owner `primary`; AI `tertiaryContainer` with “AI” label; max width 75% / 560 dp; 12 dp radius with a 4 dp tail.
6. Composer: 48 dp field, 48 dp send button, error text above, disabled while blank/over limit.

#### Import

1. Process header with step and segmented progress.
2. Upload: drop zone (surfaceContainerLow, 1 dp dashed outline), file card, format/size hint, primary Continue, secondary Skip (onboarding only).
3. Mapping: column list with dropdowns, required/optional labels, inline errors, primary Confirm mapping.
4. Validation: summary card (total/valid/invalid/skipped), row list, “Fix issues” / “Continue”.
5. Preview: summary (insert/update/unchanged), table/cards, primary Import.
6. Result: status header, counts card, failed/invalid rows, primary Done / Retry.
7. One content width (560 dp for forms, 720 dp for tables); one header component.

#### Working hours

1. Top bar: back, “Working hours”, Save action.
2. Supporting text: “Customers see when you're open.”
3. Day rows: day name, open/closed switch, opens/closes time fields; “Copy to all days” action.
4. Sticky Save bar; inline validation for close ≤ open.
5. Onboarding: Skip action in the top bar.

#### Auth

1. Centered logo (gradient, 96–120 dp), title `headlineSmall`, subtitle `bodyMedium`.
2. Fields with reserved supporting text; primary button 56 dp full width; text links.
3. Error summary above the button; inline field errors; cooldown message.
4. No colored header; background `background`; content max 400 dp.
5. Keyboard-aware scroll; button reachable at 200% font scale.

#### Settings / business profile

Two secondary destinations, reached from the Home top-bar profile action.

- **Profile** owns business identity: logo, name, category, phone, address, description. The logo is read and validated on `Dispatchers.IO` before upload: JPEG/PNG/WebP, at most 10,000,000 bytes (decimal) and 25 million pixels. Text fields show inline errors and a character counter (name required, contract max lengths).
- **Settings is the app hub**, with sections in this order: Business (payment/delivery switches + fee/policies/notes), FAQs, App (theme, language), Account (logout), About (app version). There are no working-hours/import links (they are Home cards) and no email/password/privacy/terms (no API).
- **Explicit save:** the whole Business section uses one Save button and one PATCH containing only changed fields. It is disabled when nothing changed or validation fails. Theme and language apply locally and instantly.
- **Clear semantics:** an emptied text field or fee sends an explicit JSON null; unchanged fields are omitted. The delivery fee accepts `^\d{1,10}(\.\d{1,2})?$`, rejects negatives, treats `0`/`0.00` as free and empty as unspecified, and normalizes to two decimals. No currency label is hardcoded.
- **FAQs:** position is not editable. A new FAQ is appended with `position = faqTotalCount` (capped at 10,000); create/delete refetch the first page from offset 0. Inactive FAQs carry an Inactive badge. Settings and FAQs load independently, so a FAQ failure only shows a retry inside the FAQ section.
- **Logout** clears the local session even when the remote call fails, then lands on Login with the back stack cleared.

## 18. Data visualization

### 18.1 Principles

- **Answer one question per chart.** “How much did I sell this week?” not “Here are all metrics.”
- **Show the number first.** A large value + delta + period label; the chart supports it.
- **Fewer series.** Max 3; highlight one, mute the rest.
- **No chart junk.** No 3D, gradients, shadows, or decorative icons.
- **Label directly** when possible; a compact two-item legend is acceptable when one series is a muted reference.
- **Accessible summary** for every chart: a text sentence with the key values.
- **Charts live on Dashboard.** Home may show a single sparkline; lists, details, forms, and chat show none.
- **No chart before its data exists.** These rules apply to the shipped Dashboard v2 chart.

### 18.2 Chart types

| Need | Chart |
|---|---|
| Trend over time | Line chart, 2 dp line, 4 dp point on hover/selected |
| Compare categories | Horizontal bar, 8 dp height, 4 dp gap, sorted descending |
| Composition (≤4) | Stacked bar or donut; prefer stacked bar for business data |
| Single KPI | Stat card with value, delta, sparkline (24 dp) |
| Progress to goal | Linear progress + value |
| Distribution | Histogram/bar; avoid pie |

### 18.3 Anatomy

- Title `bodyMedium`; period `meta`; value `moneyXL` for the dashboard hero; delta `labelMedium`.
- Plot area: 1 dp horizontal gridlines at 0/50/100%; no vertical gridlines.
- Axis labels `meta` `onSurfaceVariant`; max 5 labels; abbreviate large numbers (1.2k, 1.2M).
- Point selection/tooltip (future): `inverseSurface`, 8 dp radius, value `labelMedium`, date `meta`.
- Empty chart: a short note plus the period label; no fake baseline.
- Loading: skeleton block the size of the chart; no spinner.

### 18.4 Business-specific charts

- **Sales over time:** primary line; previous period neutral dashed.
- **Orders by status:** horizontal stacked bar or status rows with counts; use semantic tones.
- **Top products:** horizontal bars, primary; show revenue and units.
- **Low stock:** list, not chart; quantity + threshold.
- **Customer growth:** line or bar; avoid cumulative unless meaningful.
- **Response time:** line/bar with target line; target uses `outline` dashed, not red.

## 19. State patterns

| State | Pattern | Rules |
|---|---|---|
| Initial loading | Skeleton matching final layout | 4–6 rows; no full-screen spinner if layout is known. |
| Refreshing | Pull-to-refresh indicator + keep content | Do not blank the list. |
| Loading more | 24 dp spinner in footer | Keep existing rows. |
| Empty (first run) | Empty state with primary action | Explain why and what to do. |
| Empty (no results) | Empty state + clear search/filter | Distinct copy from first-run. |
| Recoverable error | Inline banner + Retry | Keep cached content. |
| Blocking error | Full-screen error + Retry + Back | Only when no content can be shown. |
| Field error | Inline under field + live region | Reserve space. |
| Action error | Snackbar + Retry | Preserve input. |
| Partial success | Inline banner/result counts | Show what succeeded and what needs attention. |
| Success | Snackbar or result screen | Factual, no celebration. |
| Offline | Persistent banner “You're offline. Showing saved data.” | Disable mutations; retry when online. |
| Permission/empty business | Guided onboarding card | One action. |

## 20. Motion

- **Standard duration:** 150–200 ms for small changes, 250–300 ms for sheets/dialogs, 300–400 ms for screen transitions.
- **Easing:** standard `FastOutSlowIn` for enter, `LinearOutSlowIn` for exit; no bounce/overshoot.
- **Crossfade** only for content swaps within the same screen (Products browse/detail); prefer shared-axis for forward/back.
- **Sheets:** slide up + scrim fade; no spring.
- **Snackbar:** slide/fade from bottom; 4–6 s.
- **Shimmer:** 1.4 s linear; respect reduced motion (static).
- **Press:** ripple + 0.98 scale only for large cards, never for list rows.
- **Haptics:** light confirmation on destructive confirm, success on save; never on scroll.

## 21. Accessibility

### 21.1 Contrast

- Body text ≥ 4.5:1; large text (≥18 sp or 14 sp bold) ≥ 3:1.
- Icons/graphical objects ≥ 3:1.
- UI boundaries (input borders, dividers) ≥ 3:1 against adjacent surface.
- Test both themes with a contrast checker; do not rely on visual judgment.

### 21.2 Touch and layout

- Minimum 48×48 dp touch target; 8 dp between targets.
- Do not place destructive actions adjacent to primary actions without spacing/confirmation.
- Support 200% font scale; use `minHeight` instead of fixed heights for text containers.
- Avoid `maxLines = 1` on critical names, amounts, and errors; allow 2 lines or ellipsis with a content description.

### 21.3 Screen readers

- Use `semantics { heading() }` for screen titles and section headers.
- Merge row semantics so TalkBack reads “Order for Mona, pending approval, EGP 250, 2 items” as one item.
- Icon-only buttons need `contentDescription`; decorative icons use `null`.
- Announce errors with `liveRegion = Polite`; do not interrupt.
- Announce loading completion for long operations (“Import complete. 42 products added.”).
- Provide a text alternative for charts.

### 21.4 Color and meaning

- Never use color alone for status; pair with text + icon/dot.
- Do not use red/green as the only distinction in charts; use labels/patterns.
- Ensure focus/selection states have a non-color cue (border, check icon, weight).

### 21.5 RTL and localization

- Mirror layouts, arrows, chevrons, and progress.
- Mirror a chart's time axis, not just the surrounding chrome, so the earliest point sits on the reading edge.
- Use `autoMirrored` icons where appropriate; do not mirror the logo.
- Keep numbers/currency LTR inside RTL text.
- Test Arabic at 200% font scale; check line height and truncation.
- Avoid concatenated strings; use plurals and formatted resources.

### 21.6 Motion and cognition

- Respect “Remove animations” / reduced motion.
- Avoid autoplay, parallax, and continuous decorative animation.
- Keep transitions under 400 ms; do not block input during animation.

## 22. Content and voice

- **Tone:** calm, competent, concise.
- **Sentence case** for titles, labels, buttons, and messages.
- **Actions are verbs:** “Approve order”, “Add product”, “Send reply”, “Import catalog”.
- **Errors:** what happened + what to do. “We couldn't approve this order because the price changed. Review the new total and try again.”
- **Empty states:** explain the value, not just the absence. “No customers yet. Customers appear here after their first chat or order.”
- **Success:** factual. “Order approved.” “3 products imported.”
- **Numbers:** locale-formatted; currency code; tabular.
- **Dates:** relative for today/yesterday; absolute for older; include time for orders/chats.
- **Terminology:** Product, Variant, Order, Customer, Chat, Catalog, Import, Working hours. Avoid “item” when “product” is meant; avoid “conversation” in user-facing copy if “chat” is clearer.

---

# Part 3 — Implementation plan

## 23. Token architecture

Proposed theme API:

```text
BrandoraTheme
├── MaterialTheme.colorScheme        // M3 roles (light/dark)
├── BrandoraTheme.semantic           // success, warning, danger, info, neutral, ai, live
├── BrandoraTheme.brand              // ink, terracotta, violet, cyan, paper (raw; cyan is logo-only)
├── BrandoraTheme.spacing            // 0..80 dp scale
├── BrandoraTheme.shapes             // none..full
├── MaterialTheme.typography         // M3 scale
└── BrandoraTheme.type               // eyebrow, meta, moneyXL..S, code
```

Rules:

- Feature code uses semantic roles, never raw hex.
- `BrandoraTheme.semantic` replaces both `BrandoraTheme.extended` and `MaterialTheme.extended`; delete the duplicate.
- `BrandoraTheme.spacing` replaces literal `dp` values for padding/gaps.
- `BrandoraTheme.shapes` replaces `RoundedCornerShape(...)` literals.
- `surfaceTint = Color.Transparent` for flat surfaces.
- Keep `isSystemInDarkTheme()`; no dynamic color, to preserve brand identity.

## 24. Migration phases

### Phase 0 — Foundation ✅ shipped (2026-11-29)

- `Color.kt` rewritten: brand tokens, full light/dark M3 schemes, `surfaceTint = Transparent`.
- `StatusStyle.kt` collapsed into one semantic model — `success`, `warning`, `danger`, `info`, `neutral`, `ai`, `live` — with `cancelled`/`inactive` → neutral and `inProgress` → info. The duplicate `BrandoraExtendedColors` and the `Hero` palette are deleted.
- `Shape.kt` and `Spacing.kt` added; `Type.kt` replaced with the full scale plus `eyebrow`, `meta`, `moneyXL/L/M/S`, `code` (tabular figures).
- `Theme.kt` now passes `typography` and `shapes`, and exposes `BrandoraTheme.semantic`, `.type`, `.shapes`, `.spacing`, `.brand`.
- Manrope 600/700, Inter 400–700, and Noto Sans Arabic 400–700 bundled as static instances (~1.1 MB); Arabic switches family and gains ~10% line height.
- `values-night/`, `values-v31/`, `values-night-v31/` themes added with a branded splash; template colors removed except `brandora_window_background`, which still carries the legacy `#F7F8FC` / `#0A0F1E` values (see §3.6 and Appendix C).
- `assembleDebug` and unit tests pass.

All 27 legacy `MaterialTheme.extended` reads were migrated to `BrandoraTheme.semantic` in Phase 1; the old accessor remains only as a `@Deprecated` alias so nothing silently regresses.

### Phase 1 — Core components ✅ shipped (2026-11-29)

Package: `com.yasminhosam.brandora.core.ui.components`

- `BrandoraHeaders.kt` — `BrandoraBrandHeader`, `BrandoraHeaderAction`, `BrandoraIconAction`, `BrandoraScreenHeader`, `BrandoraTopBar`, `BrandoraProcessHeader`.
- `BrandoraNavigation.kt` — `BrandoraDestination`, `BrandoraBottomBar`, `BrandoraNavRail`.
- `BrandoraSurfaces.kt` — `BrandoraCard`, `BrandoraSectionHeader`, `BrandoraLedgerRow`, `BrandoraStatusBadge`, `BrandoraChip`.
- `BrandoraControls.kt` — `BrandoraButton` (+ `BrandoraButtonVariant`), `BrandoraTextButton`, `BrandoraTextField`, `BrandoraSearchField`.
- `BrandoraData.kt` — `BrandoraMoney`, `BrandoraQuantity`, `BrandoraAvatar`.
- `BrandoraStates.kt` — `BrandoraEmptyState`, `BrandoraErrorState`, `BrandoraErrorBanner`, `BrandoraSkeleton`, `BrandoraLoadingList`, `BrandoraSnackbarHost`.
- `BrandoraGalleryPreviews.kt` — light, dark, and 1.3× font previews for the whole set.
- All legacy `MaterialTheme.extended` call sites migrated; `ProductsComponents` inactive product badge corrected to neutral.
- `assembleDebug` and unit tests pass.

Shipped later:

- `BrandoraDialog`, `BrandoraBottomSheet`, `BrandoraStepper`, and `BrandoraBanner` landed in Phase 3A, when the first real dialogs, sheet, and order quantities were migrated.
- `BrandoraTopBar` and `BrandoraScreenHeader` take a `subtitle`/`supporting` slot rather than owning progress or filters.

### Phase 2 — Navigation and IA ✅ shipped (2026-11-29)

Delivered:

- **Bottom bar** is now Home, Orders, Products, Dashboard, built on `BrandoraBottomBar`. Orders uses the auto-mirrored list icon, Products the cart, Dashboard the calendar; selection comes from the destination hierarchy so order detail keeps the bar.
- **Home** is the attention surface: brand header with a time-based greeting and a Chats action (attention dot), up to three pending orders with a low-stock badge, the latest open chat, three quick actions (Chats, Import, Working hours), pull-to-refresh, an inline error banner that keeps partial data, and an all-clear empty state.
- **Dashboard v1** is a counts snapshot: 7 one-item requests read `pagination.totalCount` (orders total, pending, in progress, completed, cancelled, products, open chats) in parallel and are grouped into Attention / Orders / Catalog. Missing counts render as a dash, never zero. Revenue/trends were explicitly deferred with an in-product note. *(Superseded by Dashboard v2 on 2026-12-01.)*
- **Customers** is implemented but intentionally parked: `feature/customers` holds the read-only list (pagination, pull-to-refresh, retry, load-more) and identity detail, but the graph is not registered in `AppNavHost` and nothing links to it. It duplicated the chat's customer sheet. Re-enable by calling `customersGraph(nav)` once the backend adds notes, order history, or search.
- **Chats** stays a secondary graph and is now reachable from the Home header, the attention list, and the quick actions. Its customer sheet now owns the identity: avatar, name, phone, **Customer since**, AI toggle, handoff, and WhatsApp. `Customer.createdAt` was added to the domain model and is fetched once per conversation when the sheet first opens (`GET customers/{id}`); a failure simply omits the date.
- `AppNavHost` wires the inbox graph; Home tile taps use the same `popUpTo(HOME) { saveState } / launchSingleTop / restoreState` options as the bar.

Deliberate deferrals:

- `LocalBottomBarVisible` stays. Product detail, inventory, and both editors are still compose state inside the single products destination, so `isTopLevel()` cannot see them; removing the local requires making product detail a real navigation destination in Phase 3.
- The four-header rule is applied to every new screen (Home, Dashboard, Customers list/detail). Migrating the pre-existing Orders, Inbox, Products, Auth, Business, Import, and Working-hours headers is part of their Phase 3 screen pass.
- Customer notes remain blocked on a `notes` field, so the whole Customers surface is parked rather than shipped half-useful.
- List search remains blocked on a `q` parameter; no client-side pseudo-search was added.

### Phase 3 — Screen migration

#### Phase 3A — Inset contract, Orders, Chats ✅ shipped (2026-11-30)

Delivered:

- **Inset contract is now explicit.** `BrandoraBrandHeader` always consumes the status bar inset because it paints under it; the `applyStatusBarInset` opt-out was removed. Every paper screen applies `statusBarsPadding()` once at its root, secondary screens also apply `navigationBarsPadding()`, and forms add `imePadding()`. Chat stopped using `WindowInsets.safeDrawing` on its root. Tab screens still let the Scaffold's bottom-bar `innerPadding` handle the navigation bar.
- **Orders list** uses `BrandoraScreenHeader`, `BrandoraChip` filters, `BrandoraLedgerRow` rows (status badge next to the customer, tabular total and low-stock badge on the trailing side), `BrandoraLoadingList`, `BrandoraErrorState`, `BrandoraEmptyState`, and `BrandoraErrorBanner`. No search: the backend still has no `q` parameter, and no client-side pseudo-filter was added.
- **Order detail** uses `BrandoraTopBar` with the status badge in the actions, `BrandoraCard` sections, `BrandoraMoney` for every amount, `BrandoraBanner` for review/notification states, and `BrandoraDialog` for the price-change and reject dialogs. The reject reason uses `BrandoraTextField`.
- **Order form** uses `BrandoraTopBar`, `BrandoraCard` pickers, `BrandoraTextField` for notes, `BrandoraStepper` for quantities, and a 48 dp `BrandoraButton` with a stable loading label.
- **Chats list** uses `BrandoraScreenHeader`, chips, `BrandoraAvatar` rows, `BrandoraStatusBadge` for wants-to-buy (success) and needs-reply (warning), and the new `footer` slot on `BrandoraLedgerRow`.
- **Chat detail** uses `BrandoraTopBar` with the customer avatar and a person action that opens the sheet, `BrandoraBanner` for handoff (warning) and purchase intent (success), violet AI bubbles (`semantic.ai`), bordered customer bubbles, and a token-based composer. The customer sheet uses `BrandoraBottomSheet`, `BrandoraCard`, `BrandoraButton`, and keeps **Customer since**.
- **New components:** `BrandoraBanner` (generic tonal banner; `BrandoraErrorBanner` now delegates to it), `BrandoraDialog`, `BrandoraBottomSheet`, `BrandoraStepper`, `BrandoraShapes.bubbleIn` / `bubbleOut`, and the `footer` slot on `BrandoraLedgerRow`. The gallery previews cover the banner and stepper.

**Dashboard v2 — analytics ✅ shipped (2026-12-01)**

The analytics endpoint landed, so the counts snapshot was replaced rather than extended.

- **One hero, not a tile grid.** `RevenueTrendCard` owns revenue, the localized previous-period delta, a this/previous legend, and a two-series line chart. The chart mirrors its time axis in RTL and uses a neutral dashed previous series. No fake baseline: a period with fewer than two points says so.
- **Summary ledger.** A single `BrandoraCard` lists Orders, Avg. order value, and Units sold with tabular figures and localized deltas. Positive/negative use the semantic success/danger tones, never the action accent; near-zero change reads “No change”.
- **Top products.** `BrandoraLedgerRow`s with a rank badge, units/share subtitle, and tabular revenue; the section action opens Products.
- **Header and range.** The Dashboard brand header is solid `primary` (Home keeps the only gradient) with a refresh action that becomes a spinner while refreshing. The range chips moved off the saturated header onto paper as `BrandoraChip`s, with a compact trailing spinner while a new range loads.
- **States.** First load uses a dashboard skeleton; a failed first load uses `BrandoraErrorState`; a failed refresh keeps the data and shows `BrandoraErrorBanner`; a zero-sales period uses `BrandoraEmptyState` with “View orders”. The Dashboard no longer links to Chats; it answers “how is the business doing?”.
- **Localization.** New EN/AR strings for deltas, legend, empty/error copy, and units; dates use the locale's month names; deltas use `NumberFormat`.
- **Contrast.** Brand-header eyebrow and supporting text moved from 0.72/0.82 alpha to 0.92 so secondary text clears 4.5:1 on the terracotta fill.

**Profile & Settings — app hub ✅ shipped (2026-12-01)**

- **Navigation:** `Routes.PROFILE` and `Routes.SETTINGS` are registered; Home's profile action opens Profile, Profile opens Settings, and logout clears to Login. Both screens collect their one-shot effects through small nav graphs.
- **Layout:** both are secondary paper screens with root `statusBarsPadding()`, `navigationBarsPadding()`, and `imePadding()`; no duplicate resume refresh, so unsaved edits survive backgrounding and the logo picker.
- **Profile:** logo picker validation moved off the main thread and checks MIME type, byte size, and pixel count before reading the full file. Save sends a tri-state patch (`Unchanged` / `Clear` / `Set`) and the request body emits explicit nulls for cleared fields. Inline errors and counters use the contract limits.
- **Settings:** Business, FAQs, App, Account, About. One explicit Save for the Business section, including the four switches; only changed fields are sent. Delivery fee is validated and normalized to two decimals. Theme and language are local preferences applied without a network call (language recreates the activity through `attachBaseContext`).
- **FAQs:** no Position field; create appends at `faqTotalCount` (capped), create/delete refetch offset 0. Inactive badge added. Settings and FAQ requests are independent, with a FAQ-only retry banner. FAQ dialog uses `BrandoraDialog`, inline errors, and counters.
- **Logout:** remote result is ignored; the local session is cleared by the repository and the UI always lands on Login with a cleared back stack.
- **Shared DTO:** the duplicate profile DTO was removed; Profile reuses `feature/business`'s `BusinessProfileDto`.
- **Tests:** `ProfileViewModelTest`, `SettingsViewModelTest`, `SettingsRulesTest`, and JSON patch tests cover partial saves, explicit clears, fee validation, FAQ append/refetch, logout, theme/language, and logo rejection.

**Contract note:** the Settings text fields use a 5,000-character cap because the backend contract in this repo does not publish per-field limits; revisit if the API documents tighter bounds.

Remaining:

- **Phase 3B — Products** browse/detail/editor/inventory; make product detail a real navigation destination and delete `LocalBottomBarVisible`.
- **Phase 3C — Flows:** Auth + business creation (scroll/IME), Import flow (single header, one content width), Working hours. Profile/Settings shipped 2026-12-01.
- **Phase 3D — Customers re-enable** (notes, order history, search) — the Phase 2 code is parked, not deleted.

### Phase 4 — Data, motion, accessibility (3–4 days)

- Extend Dashboard v2 (top customers, AI metrics) when those endpoints land.
- Add search to lists.
- Apply skeletons/empty/error/success states everywhere.
- Motion spec + reduced motion.
- Contrast, font scale, TalkBack, RTL, tablet QA.
- Screenshot regression for light/dark/phone/tablet.

## 25. Acceptance criteria

A screen is “design-system compliant” when:

- It uses exactly one header from `BrandoraBrandHeader`, `BrandoraScreenHeader`, `BrandoraTopBar`, `BrandoraProcessHeader`; `BrandoraBrandHeader` appears only on Home, Dashboard, or Import result. Auth uses `AuthBrandHeader` on `background`; Splash uses the window background resource.
- No more than three tinted surfaces are visible at once, and no data figure is rendered in `primary`.
- All colors come from theme roles; no raw hex. Arbitrary alpha-based text hierarchy is prohibited; documented component-specific alpha values that pass contrast validation are allowed (for example, brand-header secondary text at 0.92).
- All spacing uses the 4/8 dp scale; no 10/14/20 dp one-offs (except documented content widths).
- All shapes use the shape scale; no literal `RoundedCornerShape`.
- All text uses a type token; no `FontWeight` overrides at call sites.
- Money/quantities use tabular figures and the money component.
- Status uses `BrandoraStatusBadge` with text + tone; no color-only state.
- Lists use `BrandoraLedgerRow`; cards only for grouped content/actions.
- Loading uses skeletons; empty/error/success use shared components.
- Touch targets ≥48 dp; contrast targets met; 200% font scale passes.
- RTL/Arabic passes; icons mirror correctly.
- Tablet layout uses rail/two-pane where specified.
- Light and dark screenshots are reviewed together.

## 26. Decisions recorded and remaining questions

### 26.1 Decided (2026-11-28)

| Topic | Decision |
|---|---|
| Design direction | **The Calm Ledger**, approved with more color. A filled brand header anchors Home and Dashboard; Home keeps the only gradient. Dashboard pairs one paper hero with a rules-based summary and a ledger list; tonal containers are reserved for attention. |
| Bottom navigation | **Four tabs: Home, Orders, Products, Dashboard.** |
| Chats | Secondary full-screen surface. Reached from the Home header icon (attention dot), Home attention row, Home chat preview, and order detail. Its header sheet is the single customer surface: identity, Customer since, AI toggle, WhatsApp. |
| Customers | **Parked.** The list/detail are implemented in `feature/customers` but not wired: they duplicated the chat's customer sheet. Re-enable when the backend adds notes, order history, or search. |
| Customers scope (v1) | Read-only list and identity detail. Notes are deferred until the backend adds a `notes` field; no creation form, tags, segments, or custom fields. |
| Dashboard scope | **v2 shipped 2026-12-01** against the dashboard endpoint: range selector, revenue trend, summary, top products, and honest empty/error states. The counts snapshot is gone. |
| Fonts | **Manrope + Inter + Noto Sans Arabic** approved and required in Phase 0. |
| Header model | Four components: `BrandoraBrandHeader`, `BrandoraScreenHeader`, `BrandoraTopBar`, `BrandoraProcessHeader`. Exactly one per screen. |
| Window insets | The screen root owns them. `BrandoraBrandHeader` is the only header that consumes the status bar (it paints full-bleed); all other headers consume none. Secondary screens add `navigationBarsPadding()`; forms add `imePadding()`. |
| Gradient | Home brand header only (two stops, terracotta → deep terracotta). Dashboard uses solid `primary`. Never on components, buttons, cards, or charts. |
| Palette | The action accent is terracotta `#C2410C` (revised 2026-12-01; confirmed 2026-12-16 — see §26.1.1); raw tokens are `Terracotta` / `TerracottaDeep`. Violet stays AI-only; the `live` tone stays live-only; raw cyan is retained for the logo. |
| Color budget | Max one brand surface and three tinted containers per screen; figures never rendered in `primary`. |

### 26.1.1 Palette decision (2026-12-16)

The palette is synchronized with `Color.kt`, which is the source of truth:

| Token | Value | Role |
|---|---|---|
| Primary action | `#C2410C` | Terracotta; buttons, links, selected states |
| Primary container | `#FFEDD5` | Tonal surfaces and selected indicators |
| Dark primary | `#FB923C` | Lighter Terracotta for dark theme |
| Brand Ink | `#140F0C` | Dark background and high-contrast ink |
| Home gradient | `#C2410C → #9A3412` | Home brand header only; Dashboard stays solid |
| Violet | `#5B3BB5` | Reserved for AI and assisted experiences |
| Cyan (raw brand token) | `#38BDF8` | Retained for the existing logo; live indicators and chart highlights use the semantic `live` tone (`#0E7490` light / `#67E8F9` dark) |

Semantic tones remain application states, not brand actions. Navy and indigo are no longer part of the active palette.

### 26.2 Findings from the codebase

| Question | Finding |
|---|---|
| Currency | Orders carry `order.currency`; the dashboard endpoint returns a `currency` for its aggregates. The business profile still has no currency field. |
| Customers source | `GET businesses/{businessId}/customers` and `.../customers/{customerId}` already exist, paginated with `totalCount`. No new endpoint is needed for the list. |
| Customers fields | `CustomerDto` = `id, businessId, phone, name, createdAt, updatedAt`. No notes, tags, lifetime value, or order history. |
| Dashboard metrics | `GET businesses/{businessId}/dashboard?range=today\|7d\|30d\|12m` returns currency, the period and previous period, KPI values with deltas, trend points, and top products. Top customers and AI metrics are not exposed yet. |
| Home greeting | No owner-name field is exposed to the UI, and the business name is not cached locally. Home greets by time of day; personalising with the business name would need an extra profile request. |

### 26.3 Data feasibility

| Surface | Available today | Missing |
|---|---|---|
| Home today strip | Order counts by status, open chats, customer count | Sales revenue; “new today” counts (no date filter on any list) |
| Home attention | Pending approvals (3-item page + `totalCount`); latest open chat; per-order low-stock flag from the loaded page; open-chat `totalCount` | Sales revenue; “new today” counts (no date filter on any list); a true low-stock count (no threshold) |
| Dashboard | Dashboard endpoint: revenue, order/sales KPIs with previous-period deltas, trend points, top products, currency | Top customers, AI metrics, low-stock threshold |
| Customers list | List, pagination, `totalCount` (implemented, not wired) | Search (no `q` parameter); a reason to exist beside Chats |
| Customers detail | Name, phone, created date (implemented, not wired) | Notes persistence, lifetime value, order history, chat history |
| Search on any list | — | No `q` parameter on orders, products, customers, or conversations. Search would only cover already-loaded pages. |

**Blocking questions for you:**

1. ~~**Analytics endpoint:** can the backend add `GET businesses/{businessId}/analytics?from&to` returning revenue, order counts, top products, top customers, and chat/AI metrics?~~ **Resolved (2026-12-01):** the dashboard endpoint is live; Dashboard v2 ships revenue, trend, summary, and top products. Top customers and AI metrics remain future work.
2. **Customer notes:** add `notes` to `CustomerDto` plus `PATCH .../customers/{id}`, or accept local-only notes for v1?
3. **Business currency:** ~~add `currency` to the business profile so totals can be labeled?~~ **Partially resolved:** the dashboard endpoint returns a currency; a business-profile field is still needed for non-dashboard surfaces.
4. **Low-stock threshold:** is a per-variant threshold planned? Until then only “out of stock” can be shown.
5. ~~**Dark brand header:** solid `primaryContainer` or the deep terracotta wash from §14.2?~~ **Resolved:** Dashboard and Import result use solid `surfaceContainerHigh` with `onSurface` content; Home keeps its dark two-stop gradient (`#29201B → #3A2519`) per §14.2.
6. **List search:** add a `q` parameter to the orders, products, customers, and conversations endpoints, or accept search over loaded pages only? The design assumes real search on every list.

---

# Appendix A — Token reference

## A.1 Spacing

`0, 2, 4, 8, 12, 16, 20, 24, 32, 40, 48, 64, 80` dp.

## A.2 Shapes

`0, 4, 8, 12, 16, 24, full` dp.

## A.3 Type tokens

`displayLarge, displayMedium, displaySmall, headlineLarge, headlineMedium, headlineSmall, titleLarge, titleMedium, titleSmall, bodyLarge, bodyMedium, bodySmall, labelLarge, labelMedium, labelSmall, eyebrow, meta, moneyXL, moneyL, moneyM, moneyS, code`.

## A.4 Semantic tones

`success, warning, danger, info, neutral, ai, live` — each with `content`, `container`, `onContainer`, `border`.

## A.5 Status mapping

| Domain state | Tone |
|---|---|
| `PENDING_APPROVAL` | warning |
| `IN_PROGRESS` | info |
| `COMPLETED` | success |
| `CANCELLED` | neutral |
| `REJECTED` | danger |
| `UNKNOWN` | neutral |
| Product inactive | neutral |
| Product not sellable | warning |
| Low stock | warning |
| Out of stock | danger |
| Needs reply | warning |
| AI handoff | warning |
| Wants to buy | info |
| AI active | ai |
| Live/syncing | live |

# Appendix B — Current-to-new mapping

| Current | New |
|---|---|
| `NavyPrimary #1E3A8A` | `primary #C2410C` (light) |
| `CyanPrimary #38BDF8` (dark primary) | `primary #FB923C` (dark); cyan retained for the logo, live indicators use the `live` tone |
| `VioletTertiary #5B21B6` | `tertiary #5B3BB5`; AI tone `#5B3BB5` / `#CFBDFF` |
| `LightBackground #F4F6FB` | `background #FAFAF9` |
| `DarkBackground #0A1224` | `background #140F0C` |
| `StatusLight.InProgressContent = Info` | `info` (slate-blue), not violet |
| `StatusLight.RejectedContent = Error` | `danger` |
| `cancelled = danger` | `cancelled = neutral` |
| `inactive = danger` | `inactive = neutral` |
| `handoff = errorContainer` | `handoff = warning`; AI identity/active = `ai` |
| `price = primary` | `money = onSurface` |
| `StatusBadge` pill vs `OrderStatusChip` 8 dp | one pill badge |
| `Button` 52 dp / 16 dp shape | 48 dp / 12 dp |
| `TopAppBar` only on Products | `BrandoraTopBar` on all details |
| Filled navy headers on every screen | `BrandoraBrandHeader` on Home/Dashboard/Import result only; paper headers elsewhere, auth uses its centered logo lockup |
| `LocalBottomBarVisible` | graph-derived visibility (deferred: products detail is still compose state) |
| `BrandoraTheme.extended` + `MaterialTheme.extended` | one `BrandoraTheme.semantic` |

# Appendix C — Historical implementation plan

This table records the original file-impact plan. Most rows shipped in Phases 0–3A; current status and remaining work are tracked in §24. It is not a pending checklist. The remaining resource cleanup is the legacy window background noted below.

| File | Change |
|---|---|
| `core/ui/theme/Color.kt` | Replace palette with light/dark schemes + semantic tones. |
| `core/ui/theme/Theme.kt` | Wire typography/shapes; remove duplicate extended model; set `surfaceTint` transparent. |
| `core/ui/theme/Type.kt` | Replace with full `BrandoraType` scale. |
| `core/ui/theme/StatusStyle.kt` | Shipped as `ExtendedColors`; deprecated legacy aliases retained (`MaterialTheme.extended` unused). |
| `core/ui/theme/Shape.kt` | New shape scale. |
| `core/ui/theme/Spacing.kt` | New spacing scale. |
| `AppBottomBar.kt` | New 4-tab bar (Home, Orders, Products, Dashboard) + rail; remove global visibility state. |
| `BrandoraRoot.kt` | Remove bottom-bar state; update scaffold insets. |
| `AppNavHost.kt` | Add Customers and Chats as secondary graphs; keep Home and Dashboard as separate roots. (Customers graph is parked; Chats is wired.) |
| `feature/home/presentation/HomeScreen.kt` | Replace grid with the attention-first Home + brand header. |
| `feature/dashboard/...` | Replace placeholder with the performance Dashboard. |
| `feature/orders/...` | Apply ledger rows, top bar, status mapping, search. |
| `feature/products/...` | Apply ledger rows, top bar, money, badges, search, shape tokens. |
| `feature/inbox/...` | Convert to a secondary surface with back navigation; apply top bar, badges, bubble widths, AI tone. |
| `feature/catalogimport/...` | Use `BrandoraProcessHeader`, one width, shared states. |
| `feature/auth/...` | Apply form rhythm, button spec, logo sizing. |
| `feature/business/...` | Add scroll/IME; apply form components. |
| `feature/workinghours/...` | Apply top bar, day rows, sticky save. |
| `res/values/themes.xml` | Add night theme + splash. (Shipped; splash background still resolves to `brandora_window_background`.) |
| `res/values/colors.xml`, `res/values-night/colors.xml` | **Remaining:** replace the legacy `brandora_window_background` values (`#F7F8FC` light / `#0A0F1E` dark) with Paper/Ink; see §3.6. |
| `res/font/` | Add Manrope, Inter, Noto Sans Arabic (approved). |

---

**End of document.**
