const modes = {
  focus: { label: "专注中", minutes: 25 },
  short: { label: "短休息", minutes: 5 },
  long: { label: "长休息", minutes: 15 },
};

const state = {
  mode: "focus",
  remaining: modes.focus.minutes * 60,
  total: modes.focus.minutes * 60,
  running: false,
  round: 1,
  focusCount: 0,
  focusMinutes: 0,
  muted: false,
  intervalId: null,
};

const timerText = document.querySelector("#timerText");
const modeLabel = document.querySelector("#modeLabel");
const roundText = document.querySelector("#roundText");
const startButton = document.querySelector("#startButton");
const resetButton = document.querySelector("#resetButton");
const skipButton = document.querySelector("#skipButton");
const muteButton = document.querySelector("#muteButton");
const ringValue = document.querySelector(".ring-value");
const focusCount = document.querySelector("#focusCount");
const minutesCount = document.querySelector("#minutesCount");
const tabs = document.querySelectorAll(".mode-tab");
const inputs = {
  focus: document.querySelector("#focusInput"),
  short: document.querySelector("#shortInput"),
  long: document.querySelector("#longInput"),
};

function clampMinutes(value, fallback) {
  const number = Number.parseInt(value, 10);
  if (Number.isNaN(number)) return fallback;
  return Math.min(Math.max(number, 1), 90);
}

function formatTime(seconds) {
  const minutes = Math.floor(seconds / 60).toString().padStart(2, "0");
  const rest = (seconds % 60).toString().padStart(2, "0");
  return `${minutes}:${rest}`;
}

function updateButtonIcon(iconName, text) {
  startButton.innerHTML = `<i data-lucide="${iconName}"></i><span>${text}</span>`;
  lucide.createIcons();
}

function render() {
  timerText.textContent = formatTime(state.remaining);
  modeLabel.textContent = modes[state.mode].label;
  roundText.textContent = `第 ${state.round} / 4 轮`;
  focusCount.textContent = state.focusCount;
  minutesCount.textContent = state.focusMinutes;

  const progress = state.total ? state.remaining / state.total : 1;
  ringValue.style.strokeDashoffset = 703.72 * (1 - progress);

  tabs.forEach((tab) => {
    tab.classList.toggle("is-active", tab.dataset.mode === state.mode);
  });

  updateButtonIcon(state.running ? "pause" : "play", state.running ? "暂停" : "开始");
  muteButton.innerHTML = `<i data-lucide="${state.muted ? "volume-x" : "volume-2"}"></i>`;
  lucide.createIcons();
}

function applyDurations() {
  Object.entries(inputs).forEach(([mode, input]) => {
    modes[mode].minutes = clampMinutes(input.value, modes[mode].minutes);
    input.value = modes[mode].minutes;
  });
}

function setMode(mode) {
  applyDurations();
  state.mode = mode;
  state.total = modes[mode].minutes * 60;
  state.remaining = state.total;
  stopTimer();
  render();
}

function stopTimer() {
  state.running = false;
  window.clearInterval(state.intervalId);
  state.intervalId = null;
}

function completeMode() {
  if (state.mode === "focus") {
    state.focusCount += 1;
    state.focusMinutes += modes.focus.minutes;
    const nextMode = state.round % 4 === 0 ? "long" : "short";
    setMode(nextMode);
    if (nextMode === "short") state.round += 1;
  } else {
    setMode("focus");
  }
}

function tick() {
  if (state.remaining <= 0) {
    completeMode();
    return;
  }
  state.remaining -= 1;
  render();
}

function toggleTimer() {
  if (state.running) {
    stopTimer();
    render();
    return;
  }
  applyDurations();
  state.running = true;
  state.intervalId = window.setInterval(tick, 1000);
  render();
}

startButton.addEventListener("click", toggleTimer);
resetButton.addEventListener("click", () => setMode(state.mode));
skipButton.addEventListener("click", completeMode);
muteButton.addEventListener("click", () => {
  state.muted = !state.muted;
  render();
});

tabs.forEach((tab) => {
  tab.addEventListener("click", () => setMode(tab.dataset.mode));
});

Object.values(inputs).forEach((input) => {
  input.addEventListener("change", () => setMode(state.mode));
});

window.addEventListener("beforeunload", stopTimer);
lucide.createIcons();
render();
