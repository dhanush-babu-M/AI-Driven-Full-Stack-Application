import '@testing-library/jest-dom/vitest';

// Polyfill ResizeObserver for Recharts ResponsiveContainer in jsdom tests
if (typeof globalThis.ResizeObserver === 'undefined') {
  globalThis.ResizeObserver = class ResizeObserver {
    observe() {}
    unobserve() {}
    disconnect() {}
  };
}
