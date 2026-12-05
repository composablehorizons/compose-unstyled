---
"compose-unstyled": patch
---

Fix Android modals and dialogs ignoring back presses. Back is now delivered through the modal window's `OnBackPressedDispatcher`, so it also works with predictive back and when no content inside the modal has keyboard focus.
