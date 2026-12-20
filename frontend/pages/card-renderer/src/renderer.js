(function (global) {
  'use strict';

  const EASINGS = {
    linear: t => t,
    easeOutCubic: t => 1 - Math.pow(1 - t, 3),
    easeInOutCubic: t => t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2,
    step: t => t
  };

  function escapeHtml(value) {
    return String(value ?? '').replace(/[&<>"']/g, ch => ({
      '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    }[ch]));
  }

  function textLength(value) {
    return Array.from(String(value ?? '')).length;
  }

  function validateCard(card, registries = {}) {
    const errors = [];
    const warnings = [];
    const template = registries.templates?.[card?.presentation?.templateId];
    const theme = registries.themes?.[card?.presentation?.themeId];
    const animation = registries.animations?.[card?.presentation?.animationId];

    if (!card || typeof card !== 'object') return { ok: false, errors: ['卡片数据不是对象'], warnings };
    if (card.schemaVersion !== 1) errors.push('schemaVersion 必须为 1');
    if (!card.id) errors.push('缺少 id');
    if (!card.lexeme?.headword) errors.push('缺少 lexeme.headword');
    if (!Array.isArray(card.lexeme?.displayParts) || card.lexeme.displayParts.length === 0) errors.push('缺少 lexeme.displayParts');
    if (!card.meaning?.shortGlossZh) errors.push('缺少 meaning.shortGlossZh');
    if (!card.meaning?.coreMeaningZh) errors.push('缺少 meaning.coreMeaningZh');
    if (!card.meaning?.coreImageZh) errors.push('缺少 meaning.coreImageZh');

    const steps = card.evolution?.steps;
    if (!Array.isArray(steps) || steps.length < 2 || steps.length > 5) {
      errors.push('evolution.steps 必须有 2 到 5 步');
    } else {
      const ids = new Set();
      for (const step of steps) {
        if (!step.id || !step.titleZh || !step.textZh) errors.push('演变步骤缺少 id、titleZh 或 textZh');
        if (ids.has(step.id)) errors.push(`演变步骤 id 重复：${step.id}`);
        ids.add(step.id);
      }
      for (const link of card.evolution.senseLinks || []) {
        if (!ids.has(link.fromStepId)) errors.push(`引申义「${link.senseZh}」指向不存在的演变节点：${link.fromStepId}`);
      }
    }

    if (!Array.isArray(card.examples) || !card.examples.some(example => example.showOnCard)) {
      errors.push('至少需要一条 showOnCard 为 true 的例句');
    }
    if (card.media?.aspectRatio !== '4:3') errors.push('media.aspectRatio 必须为 4:3');
    if (card.media?.cleanNoText !== true) errors.push('media.cleanNoText 必须为 true');
    if (!card.media?.path) errors.push('缺少 media.path');
    const focal = card.media?.focalPoint;
    if (!focal || focal.x < 0 || focal.x > 1 || focal.y < 0 || focal.y > 1) errors.push('media.focalPoint 必须在 0 到 1 之间');

    if (registries.templates && !template) errors.push(`找不到模板：${card.presentation?.templateId}`);
    if (registries.themes && !theme) errors.push(`找不到主题：${card.presentation?.themeId}`);
    if (registries.animations && !animation) errors.push(`找不到动画配方：${card.presentation?.animationId}`);
    if (template && card.presentation.templateVersion !== template.version) {
      warnings.push(`卡片模板版本 ${card.presentation.templateVersion} 与当前模板版本 ${template.version} 不同`);
    }

    const budgets = template?.textBudgets || {};
    const checks = [
      ['shortGlossZh', card.meaning?.shortGlossZh, budgets.shortGlossZh],
      ['coreMeaningZh', card.meaning?.coreMeaningZh, budgets.coreMeaningZh]
    ];
    for (const [field, value, budget] of checks) {
      if (budget && textLength(value) > budget) errors.push(`${field} 为 ${textLength(value)} 字，超过 ${budget} 字预算`);
    }
    for (const step of steps || []) {
      if (budgets.stepTitleZh && textLength(step.titleZh) > budgets.stepTitleZh) errors.push(`步骤标题「${step.titleZh}」超过 ${budgets.stepTitleZh} 字预算`);
      if (budgets.stepTextZh && textLength(step.textZh) > budgets.stepTextZh) errors.push(`步骤正文「${step.textZh}」超过 ${budgets.stepTextZh} 字预算`);
    }
    const example = card.examples?.find(item => item.showOnCard);
    if (budgets.exampleEn && textLength(example?.en) > budgets.exampleEn) errors.push(`英文例句为 ${textLength(example.en)} 字符，超过 ${budgets.exampleEn} 字符预算`);

    return { ok: errors.length === 0, errors, warnings };
  }

  function resolvePresentation(card, registries) {
    const template = registries.templates[card.presentation.templateId];
    const theme = registries.themes[card.presentation.themeId];
    const animation = registries.animations[card.presentation.animationId];
    if (!template || !theme || !animation) throw new Error('模板、主题或动画配方不存在');
    return { template, theme, animation };
  }

  function renderCardHTML(card, resolved, options = {}) {
    const { template, theme } = resolved;
    const mediaUrl = options.mediaUrl || card.media.path;
    const example = card.examples.find(item => item.showOnCard) || card.examples[0];
    const steps = card.evolution.steps.slice(0, template.maxEvolutionSteps || 3);
    const titleParts = card.lexeme.displayParts.map(part =>
      `<span class="wc-title-part${part.emphasis ? ' is-emphasis' : ''}">${escapeHtml(part.text)}</span>`
    ).join('');
    const stepHtml = steps.map((step, index) => `
      <div class="wc-step${index === 0 ? ' is-active' : ''}" data-step-id="${escapeHtml(step.id)}">
        <b>${escapeHtml(step.titleZh)}</b><span>${escapeHtml(step.textZh)}</span>
      </div>`).join('');
    const focal = card.media.focalPoint || { x: 0.5, y: 0.5 };
    const style = [
      `--wc-bg:${theme.colors.background}`,
      `--wc-text:${theme.colors.text}`,
      `--wc-accent:${theme.colors.accent}`,
      `--wc-muted:${theme.colors.muted}`,
      `--wc-line:${theme.colors.line}`,
      `--wc-display-font:${theme.fonts.display}`,
      `--wc-body-font:${theme.fonts.body}`,
      `--wc-blur:${theme.backgroundBlurPx}px`,
      `--wc-bg-brightness:${theme.backgroundBrightness}`,
      `--wc-radius:${theme.borderRadiusPx}px`
    ].join(';');

    return `<article class="wc-card" data-card-id="${escapeHtml(card.id)}" data-template-id="${escapeHtml(template.id)}" data-title-parts="${card.lexeme.displayParts.length}" style="${escapeHtml(style)}">
  <img class="wc-bg" src="${escapeHtml(mediaUrl)}" alt="" aria-hidden="true">
  <section class="wc-top">
    <div class="wc-eyebrow">${escapeHtml(template.eyebrow)}</div>
    <h1 class="wc-title">${titleParts}</h1>
    <div class="wc-meta"><span class="wc-ipa">${escapeHtml(card.lexeme.pronunciation)}</span><span class="wc-gloss">${escapeHtml(card.meaning.shortGlossZh)}</span></div>
  </section>
  <section class="wc-media">
    <img class="wc-main" src="${escapeHtml(mediaUrl)}" alt="${escapeHtml(card.media.altZh || '')}" style="object-position:${focal.x * 100}% ${focal.y * 100}%">
    <div class="wc-rule"><span></span></div>
  </section>
  <section class="wc-bottom">
    <p class="wc-core"><b>核心</b>${escapeHtml(card.meaning.coreMeaningZh)}</p>
    <div class="wc-steps">${stepHtml}</div>
    <p class="wc-example">“${escapeHtml(example.en)}”<span>${escapeHtml(example.zh)}</span></p>
  </section>
</article>`;
  }

  function sampleAnimation(recipe, elapsedMs) {
    const duration = Math.max(recipe.durationMs || 1, 1);
    const t = Math.min(Math.max(elapsedMs / duration, 0), 1);
    const values = {};
    for (const track of recipe.tracks || []) {
      const easing = EASINGS[track.easing] || EASINGS.linear;
      const eased = easing(t);
      values[track.target] = track.from + (track.to - track.from) * eased;
    }
    return values;
  }

  function applyAnimation(root, values) {
    if (!root) return;
    const set = (name, value) => { if (value !== undefined) root.style.setProperty(name, value); };
    set('--wc-media-scale', values['media.scale']);
    set('--wc-media-y', values['media.translateY'] === undefined ? undefined : `${values['media.translateY']}cqw`);
    set('--wc-media-brightness', values['media.brightness']);
    set('--wc-bg-brightness', values['background.brightness']);
    set('--wc-emphasis-y', values['title.emphasisY'] === undefined ? undefined : `${values['title.emphasisY']}cqw`);
    set('--wc-rule-progress', values['accentRule.progress']);
    if (values['evolution.activeIndex'] !== undefined) {
      const active = Math.round(values['evolution.activeIndex']);
      root.querySelectorAll('.wc-step').forEach((step, index) => step.classList.toggle('is-active', index === active));
    }
  }

  function createPlayer(root, recipe) {
    let raf = 0;
    let start = 0;
    let pausedAt = 0;
    let playing = false;
    const total = recipe.durationMs + (recipe.holdEndMs || 0);

    function frame(now) {
      if (!playing) return;
      if (!start) start = now - pausedAt;
      let elapsed = now - start;
      if (elapsed >= total) {
        if (!recipe.loop) {
          applyAnimation(root, sampleAnimation(recipe, recipe.durationMs));
          playing = false;
          return;
        }
        start = now;
        elapsed = 0;
      }
      applyAnimation(root, sampleAnimation(recipe, elapsed));
      raf = requestAnimationFrame(frame);
    }

    return {
      play() {
        if (playing) return;
        playing = true;
        start = 0;
        raf = requestAnimationFrame(frame);
      },
      pause() {
        if (!playing) return;
        playing = false;
        cancelAnimationFrame(raf);
        pausedAt = performance.now() - start;
      },
      restart() {
        cancelAnimationFrame(raf);
        playing = true;
        pausedAt = 0;
        start = 0;
        raf = requestAnimationFrame(frame);
      },
      stop() {
        playing = false;
        cancelAnimationFrame(raf);
        pausedAt = 0;
        applyAnimation(root, sampleAnimation(recipe, 0));
      },
      get playing() { return playing; }
    };
  }

  const api = { validateCard, resolvePresentation, renderCardHTML, sampleAnimation, applyAnimation, createPlayer, escapeHtml };
  if (typeof module !== 'undefined' && module.exports) module.exports = api;
  global.WordCardRenderer = api;
})(typeof window !== 'undefined' ? window : globalThis);
