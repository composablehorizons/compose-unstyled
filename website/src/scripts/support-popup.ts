// Mirrors the support popup on composables.com: it appears once a browser session, after the page has been in view for a
// minute. Closing it, pressing Escape or sponsoring ends it for the session; "Maybe later" brings it back in ten minutes.
// ?support=1 shows it straight away; automated browsers never see it otherwise.
type PopupState = { state: 'closed' } | { state: 'later'; at: number };

const storageKey = 'support-popup';
const firstDelay = 60 * 1000;
const laterDelay = 10 * 60 * 1000;
const popup = document.querySelector<HTMLElement>('[data-support-popup]')!;
let timer: number | undefined;

const save = (state: PopupState) => {
  try { sessionStorage.setItem(storageKey, JSON.stringify(state)); } catch {}
};

const saved = (): PopupState | null => {
  try { return JSON.parse(sessionStorage.getItem(storageKey) ?? 'null'); } catch { return null; }
};

const show = () => {
  clearInterval(timer);
  save({ state: 'closed' });
  popup.hidden = false;
};

const hide = (state: PopupState) => {
  clearInterval(timer);
  save(state);
  popup.hidden = true;
};

// Counts down only while the page is in view, so a tab left in the background doesn't ask when the visitor returns.
const showAfter = (delay: number) => {
  clearInterval(timer);
  let left = delay;
  let last = Date.now();
  timer = window.setInterval(() => {
    const now = Date.now();
    if (document.visibilityState === 'visible') left -= now - last;
    last = now;
    if (left <= 0) show();
  }, 1000);
};

popup.querySelectorAll('[data-support-popup-close]').forEach(control => {
  control.addEventListener('click', () => hide({ state: 'closed' }));
});
popup.querySelector('[data-support-popup-later]')!.addEventListener('click', () => {
  hide({ state: 'later', at: Date.now() + laterDelay });
  showAfter(laterDelay);
});
document.addEventListener('keydown', event => {
  if (event.key === 'Escape' && !popup.hidden) hide({ state: 'closed' });
});

if (new URLSearchParams(location.search).get('support') === '1') {
  show();
} else if (!navigator.webdriver) {
  const state = saved();
  if (!state) showAfter(firstDelay);
  else if (state.state === 'later') showAfter(Math.max(5000, state.at - Date.now()));
}
