// Run the shipped page module with a recording audio element and CheerpJ adapter.
import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
import {runInNewContext} from 'node:vm';

const html = readFileSync('web/index.html', 'utf8');
const body = html.match(/<script type="module">([\s\S]*?)<\/script>/)[1];
const handlers = {};
const sources = [];
let cue = 'battle';
let nextPoll;
let finish;
let plays = 0;
const audio = {
  addEventListener(event, fn) { handlers[event] = fn; },
  set src(value) { sources.push(value); },
  async play() { plays++; },
  pause() {}
};
const button = {
  addEventListener(event, fn) { handlers[event] = fn; },
  setAttribute() {}
};
const page = runInNewContext('(async () => {' + body + '})()', {
  location: {pathname: '/climb/index.html', search: '?seed=0'},
  document: {getElementById: id => ({bgm: audio, music: button, status: {}})[id]},
  cheerpjInit: async () => {}, cheerpjCreateDisplay() {},
  cheerpjRunJar: (...args) => {
    assert.deepEqual(args, ['/app/climb/game.jar', '/app/climb/', '--climb-seed', '0']);
    return new Promise(resolve => { finish = resolve; });
  },
  cjFileBlob: async path => {
    assert.equal(path, '/files/music-state.txt');
    return new Blob([cue + ' false\n']);
  },
  setTimeout: (fn, ms) => { assert.equal(ms, 500); nextPoll = fn; },
  URLSearchParams
});
await new Promise(resolve => setImmediate(resolve));
handlers.click();
assert.equal(plays, 1);
for (const track of ['camp','greenwood','frostpass','cinder','boss','camp','camp']) {
  cue = track;
  await nextPoll();
}
assert.deepEqual(sources, ['camp','greenwood','frostpass','cinder','boss','camp'].map(
  track => 'assets/music/' + track + '.wav'));
assert.equal(plays, 7);
handlers.error();
assert.equal(sources.at(-1), 'assets/music/battle.wav');
finish();
await page;
console.log('Page module with mocked CheerpJ and audio: seed 0 forwarded; /files/music-state.txt polled every 500 ms; five climb sources selected; Boss to Camp switched; repeated Camp retained its source; media error selected battle.wav.');
