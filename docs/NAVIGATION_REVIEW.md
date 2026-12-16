# STRIDE navigation review

13 December 2026 · Android 0.21.0 to 0.22.1

## Verdict

I went to Compete and saw FRIENDS. Tapping Compete again left me there. Back was the only obvious escape, and it led to Compare. Three labels for one journey is a serious orientation failure. The running photography works as an identity on Home. Repeating visual emphasis on utility screens wastes space that should show the next action.

This is a task review, with one point for each evidenced outcome. It replaces the impression scores. These ten checks focus on navigation. They are not a store rating, a usage study or a measure of specification completion. A missing or unverified outcome earns zero.

| Customer task | 0.21 | 0.22 | Evidence |
|---|---|---|---|
| Choose setup or browse without signing in | 1 | 1 | Welcome render and source |
| Locate import from empty Home | 1 | 1 | Home renders and new phone label |
| See all five tabs at enlarged type | 1 | 1 | Compact Compose renders |
| Keep a personalized tab order across update | 1 | 1 | Phone retained Health, Friends, Home, comparison, account/settings positions |
| Switch away from group competition and return to the comparison root | 0 | 1 | Old phone opened FRIENDS, new phone returned to Stats |
| Escape a nested group screen by tapping the current tab | 0 | 1 | Reproduced both paths on phone |
| Open requests by task name without knowing the containing menu | 0 | 1 | No old task finder. Find opened Friend requests on phone |
| Open permission controls directly from settings | 0 | 1 | Old Health buried Permissions below import. New phone opened Access |
| Find group competition under a matching heading | 0 | 1 | Old Friends and Rooms. New Group challenges and Choose a group on phone |
| Complete a shared comparison with two live accounts | 0 | 0 | Unverified in both builds |
| **Total** | **4/10** | **9/10** | Navigation only |

The on-device route checks used 0.22.0. The 0.22.1 follow-up changes the signed-out selector and overview. Onboarding was inspected using fixtures to preserve the existing install. No sign-out, permission grant, live health import, message or challenge creation was part of this review.

## Quick wins

* Compete promised a contest even when I wanted to read my stats. Compare now opens Stats. Challenges shows 1-on-1 and group choices.
* Profile hid important controls. Settings opens a compact list with separate icons and text. Account holds identity and verified XP. Demos and drafts are separate.
* Friends competed with rankings for attention. My friends, Groups and Requests each have a dedicated place. Paste a username with or without @. Remove and block live under Manage friendship.
* On a narrow screen the authentication choices resembled filter tags. The larger selector stacks as needed. Selecting the current mode formerly erased a typed password. Switching modes or leaving the app still clears it.
* The overview is replayable in Settings. Read Earlier updates for the full 0.22.0 change list.

## Bold bets

1. **Find a task** lets someone who remembers “rooms” or “profile” recover after a rename. Search 14 local actions from the main screens. Select a result to jump directly to its destination.
2. **Predictable tab behavior** saves people from unwinding deep screens. Tap a main tab for its starting point. The tradeoff is losing the old subpage when switching tasks.
3. **Separate import, saved history and access** so checking yesterday's records never requires opening a permission flow. Health offers Import, Saved and Access. Deleting saved totals requires confirmation.
4. **Proposed next step for comparisons**. When two people have different dates, show the last overlapping period with a Preview button. Require explicit sharing and distinguish absent records from zero. Verify with two accounts before shipping.

## Accessibility and remaining friction

The section selector exposes a selected tab role, groups choices, allows at least 48 dp height and stacks by width and font scale. Large text navigation uses additional rows. Selection has a visible marker on the bottom bar. Check the screen reader announces the selected tab once, reads headings after a jump and returns focus after closing Find. Test Tab, Shift+Tab, Enter and Escape with a physical keyboard. None of these assistive technology checks has been signed off.

The upper-right Find control is a long reach. Keep primary actions reachable through the bottom tabs and test a bottom shortcut with one-handed users. The small Find label sits near the bright sky in the Home photo. Check contrast against the brightest crop in every theme, add a solid backing where needed, and check enlarged type with the keyboard open. A preview cannot establish contrast or focus order across devices. The task search currently tokenizes English letters and digits only.

See [the previous audit](PRODUCT_AUDIT.md) for XP, onboarding and provider error cases. See [project status](../PROJECT_STATUS.md) for release blockers.
