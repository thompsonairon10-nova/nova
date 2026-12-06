# Nova — Premium Light and Dark Themes — design specification of record

Owner's specification, given 2026-11-19 13:59 EST (his text,
abridged only in its section numbering). Two complete themes,
same layout/dimensions/structure/functionality — only the
visual appearance changes. Centralized theme resources and
design tokens, never scattered hardcoded colors. Every existing
and future component supports both themes automatically.

## Light theme
- Background pure white #FFFFFF; primary content white;
  secondary surfaces #F7F7F8; dividers #E5E5E5. No unnecessary
  shadows or decorative gradients; clean and spacious.
- Navigation: white surfaces, dark charcoal text, minimal dark
  icons, light-gray hover/selected, active clearly distinct.
- Toolbar: white, dark text/icons, subtle separators.
- Chat: white background, dark charcoal text, clear user vs
  assistant separation, minimal decoration, full Markdown /
  code / table / list rendering.
- User messages: subtle light-gray surfaces, soft rounded
  corners, no excessive borders/shadows.
- Assistant messages: white, clean typography and hierarchy.
- Input: white or #F7F7F8 surface, subtle gray border, dark
  text, gray placeholder, dark send icon, attachment + voice
  controls visible, rounded balanced shape.
- Buttons: dark primary with white text; light secondary;
  clear disabled/active/pressed/loading states.
- Menus/dialogs: white, subtle borders and shadows, consistent
  radii and padding.
- Coding/debugging workspace: white surfaces, light-gray
  panels, clear syntax highlighting, visible error/success
  indicators.

## Dark theme
- Background deep charcoal #212121 (not pure black); primary
  surfaces #212121; secondary #2F2F2F; elevated panels #303030;
  dividers #424242. Comfortable contrast.
- Navigation: deep charcoal, white/soft-gray text, subtle gray
  selected states, active clearly visible.
- Toolbar: deep charcoal, white text/icons, no glow/gradients.
- Chat: deep charcoal, white/soft-gray text, clear hierarchy.
- User messages: subtle dark-gray surfaces, white text, soft
  corners, no excessive shadows.
- Assistant messages: deep charcoal, white text, professional
  code blocks.
- Input: dark-gray surface, subtle gray border, white text,
  muted placeholder, white send icon.
- Buttons: light primary with dark text; dark secondary; clear
  active/pressed/disabled/loading states.
- Menus/dialogs: charcoal, white text, appropriate elevation.
- Coding/debugging workspace: deep charcoal, dark panels,
  readable highlighting, errors/warnings/success distinct.

## Shared
Identical layouts, dimensions, typography, spacing, radii,
navigation behaviour, animations in both themes. Accessibility
and contrast proper. Responsive Android layouts.

## Switching
Light / Dark / System Default (her existing Appearance
options). Switching updates the whole app immediately, no
restart; the preference is saved and restored on reopen; no
component may remain stuck in the previous theme.

## Implementation and verification (owner's requirements)
Inspect her actual framework and architecture first; do not
copy code blindly from another framework. Preserve her
identity, features, screens, databases, user data. Update all
technical documentation. Test every screen in both themes —
navigation, animations, dialogs, inputs, code blocks, error
states. A separate theme implementation and testing report.
No completion claim until both themes are implemented and
tested.
