(function () {
  'use strict';
  const R = window.WordCardRenderer;
  const state = { cards: [], registries: null, current: null, player: null };

  async function loadJson(path) {
    const response = await fetch(path);
    if (!response.ok) throw new Error(`读取失败：${path}`);
    return response.json();
  }

  function registry(items) {
    return Object.fromEntries(items.map(item => [item.id, item]));
  }

  async function loadData() {
    if (window.WORD_CARD_BUNDLE) return window.WORD_CARD_BUNDLE;
    const [windDown, duck, template, theme, unwind, dive] = await Promise.all([
      loadJson('data/cards/wind-down.json'),
      loadJson('data/cards/duck.json'),
      loadJson('data/templates/magazine-9x16.json'),
      loadJson('data/themes/deep-green-orange.json'),
      loadJson('data/animations/unwind.json'),
      loadJson('data/animations/dive.json')
    ]);
    return {
      cards: [windDown, duck],
      registries: {
        templates: registry([template]),
        themes: registry([theme]),
        animations: registry([unwind, dive])
      }
    };
  }

  function showCard(card) {
    state.current = card;
    const resolved = R.resolvePresentation(card, state.registries);
    const validation = R.validateCard(card, state.registries);
    const stage = document.querySelector('#stage');
    stage.innerHTML = R.renderCardHTML(card, resolved);
    const root = stage.querySelector('.wc-card');
    state.player?.stop();
    state.player = R.createPlayer(root, resolved.animation);
    state.player.play();
    document.querySelector('#play').textContent = '暂停动画';
    document.querySelectorAll('[data-card]').forEach(button => {
      button.classList.toggle('is-current', button.dataset.card === card.id);
    });
    const status = document.querySelector('#status');
    status.textContent = validation.ok
      ? `校验通过：${card.id}，模板 ${resolved.template.id}，动画 ${resolved.animation.id}`
      : `校验失败：${validation.errors.join('；')}`;
    status.className = validation.ok ? 'status ok' : 'status error';
    document.querySelector('#data-view').textContent = JSON.stringify(card, null, 2);
  }

  async function init() {
    const bundle = await loadData();
    state.cards = bundle.cards;
    state.registries = bundle.registries;
    const switcher = document.querySelector('#switcher');
    switcher.innerHTML = state.cards.map(card =>
      `<button type="button" data-card="${card.id}">${card.lexeme.headword}</button>`
    ).join('');
    switcher.addEventListener('click', event => {
      const button = event.target.closest('[data-card]');
      if (!button) return;
      showCard(state.cards.find(card => card.id === button.dataset.card));
    });
    document.querySelector('#play').addEventListener('click', event => {
      if (!state.player) return;
      if (state.player.playing) {
        state.player.pause();
        event.currentTarget.textContent = '播放动画';
      } else {
        state.player.play();
        event.currentTarget.textContent = '暂停动画';
      }
    });
    document.querySelector('#restart').addEventListener('click', () => {
      state.player?.restart();
      document.querySelector('#play').textContent = '暂停动画';
    });
    showCard(state.cards[0]);
  }

  init().catch(error => {
    const status = document.querySelector('#status');
    status.textContent = `加载失败：${error.message}。请用本地服务器打开，或打开 preview-standalone.html`;
    status.className = 'status error';
  });
})();
