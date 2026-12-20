const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const R = require('../src/renderer.js');

const root = path.resolve(__dirname, '..');
const readJson = file => JSON.parse(fs.readFileSync(path.join(root, file), 'utf8'));
const cards = [readJson('data/cards/wind-down.json'), readJson('data/cards/duck.json')];
const registries = {
  templates: { 'magazine-9x16': readJson('data/templates/magazine-9x16.json') },
  themes: { 'deep-green-orange': readJson('data/themes/deep-green-orange.json') },
  animations: {
    unwind: readJson('data/animations/unwind.json'),
    dive: readJson('data/animations/dive.json')
  }
};

for (const card of cards) {
  const validation = R.validateCard(card, registries);
  assert.equal(validation.ok, true, `${card.id}: ${validation.errors.join('; ')}`);
  const html = R.renderCardHTML(card, R.resolvePresentation(card, registries));
  assert.match(html, /wc-media/);
  assert.match(html, new RegExp(card.lexeme.headword.split(' ')[0]));
  assert.equal((html.match(/class="wc-step[ "]/g) || []).length, 3);
  assert.doesNotMatch(html, /douyin\.com|Ben Taylor|English Through Life/);
}

const start = R.sampleAnimation(registries.animations.unwind, 0);
const end = R.sampleAnimation(registries.animations.unwind, registries.animations.unwind.durationMs);
assert.equal(start['media.scale'], 1.08);
assert.equal(end['media.scale'], 1);
assert.equal(end['evolution.activeIndex'], 2);

const broken = structuredClone(cards[0]);
broken.evolution.senseLinks[0].fromStepId = 'missing';
assert.equal(R.validateCard(broken, registries).ok, false);

console.log('renderer tests passed: 2 cards, validation, rendering, animation sampling');
