# Qbank Android v4 — Edge-to-Edge Calm UI / UX / CX Architecture

- **Zero Box-in-Box Clutter**: Eliminated floating rounded containers and nested cards. Feed posts, exam rows, mistake items, notifications, and settings use **full-bleed edge-to-edge white surfaces** (`#FFFFFF` / OLED `#0B0F17`) separated by calm `8dp` neutral stream gutters (`#EDF0F4` / `#000000`) and `0.5dp` inset hairlines — matching native Facebook & LinkedIn mobile ergonomics.
- **Content First, Chrome Second**: Scroll-collapsing `TopAppBar` (`enterAlwaysScrollBehavior`) maximizes reading area on scroll down and reveals instantly on scroll up.
- **CX Exam Ergonomics**: Horizontal question jump strip (answered / flagged / current), Flag-for-Review button (`marked` sent to `/api/v1/attempts/{id}/answers`), auto-save indicator, and Submit Confirmation guard showing answered vs unanswered count.
- **Complete 4-State Resilience**: Loaded, content-shaped full-bleed Shimmer skeleton, composed Empty state with 1-tap CTA, and Offline/Error recovery.
- **RTL & Edge-Case Hardened (`@break-ui`)**: `TextOverflow.Ellipsis` on all long Arabic/English names, `tabular-nums` (`tnum`) on all counters, graceful avatar initials fallback, >= 48dp touch targets.
