import test from 'node:test';
import assert from 'node:assert/strict';
import { createReconnectManager } from '../mobile/reconnection-manager.js';

function fakeTimers() {
  const queue = [];
  return {
    queue,
    setTimeout(fn, delay) { const item = { fn, delay, cancelled: false }; queue.push(item); return item; },
    clearTimeout(item) { if (item) item.cancelled = true; }
  };
}

test('retries with progressive delays and stops after recovery', async () => {
  const timers = fakeTimers();
  const states = [];
  let calls = 0;
  const manager = createReconnectManager({
    timers,
    delays: [1000, 2000, 5000],
    reconnect: async () => { calls++; if (calls < 3) throw new Error('offline'); },
    onState: event => states.push(event.state)
  });
  manager.start();
  assert.equal(timers.queue[0].delay, 1000);
  await timers.queue[0].fn();
  assert.equal(timers.queue[1].delay, 2000);
  await timers.queue[1].fn();
  assert.equal(timers.queue[2].delay, 5000);
  await timers.queue[2].fn();
  assert.equal(calls, 3);
  assert.equal(manager.active, false);
  assert.equal(states.at(-1), 'connected');
});

test('cancel prevents a queued retry from reconnecting', async () => {
  const timers = fakeTimers();
  let calls = 0;
  const manager = createReconnectManager({ timers, reconnect: async () => { calls++; } });
  manager.start();
  manager.cancel();
  await timers.queue[0].fn();
  assert.equal(calls, 0);
  assert.equal(manager.active, false);
});
