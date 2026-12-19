// 网页版适配层：浏览器里没有安卓桥接时，用浏览器本地存储模拟 Anki 数据。
// 在安卓 WebView 里已有 window.Android，本文件不覆盖。
(function () {
  if (window.Android) return;
  var KEY = 'anki-api-demo-web-db-v1';
  function seed() {
    return {
      decks: [
        { name: 'API演示', newCount: 0, learnCount: 0, reviewCount: 0 },
        { name: '7800 极品GRE红宝书', newCount: 300, learnCount: 0, reviewCount: 363 },
        { name: '日语::生词', newCount: 12, learnCount: 3, reviewCount: 40 }
      ],
      models: [
        { id: 1, name: 'API演示基础', fields: ['Front', 'Back'] },
        { id: 2, name: '红宝书', fields: ['单词', '音标', '解释', '红宝书', '字源', '不择手段背单词', '趣味全助记', 'Audio'] },
        { id: 3, name: '自定义字段', fields: ['key1', 'key2', 'key3', 'key4'] }
      ],
      notes: [
        { id: 1001, deck: '7800 极品GRE红宝书', modelId: 2, tags: '', values: ['abandon', '/əˈbændən/', '抛弃；放弃', '', '', '', '', ''] },
        { id: 1002, deck: '7800 极品GRE红宝书', modelId: 2, tags: '', values: ['ability', '/əˈbɪləti/', '能力；才能', '', '', '', '', ''] },
        { id: 1003, deck: '7800 极品GRE红宝书', modelId: 2, tags: '', values: ['abroad', '/əˈbrɔːd/', '到国外；在国外', '', '', '', '', ''] },
        { id: 1004, deck: '日语::生词', modelId: 1, tags: '', values: ['猫', 'ねこ'] }
      ],
      nextNoteId: 1005,
      nextModelId: 4
    };
  }
  function load() {
    try { return JSON.parse(localStorage.getItem(KEY)) || seed(); } catch (e) { return seed(); }
  }
  function save(db) { localStorage.setItem(KEY, JSON.stringify(db)); }
  function esc(s) { return String(s == null ? '' : s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;'); }
  function fieldsOf(text) {
    return String(text || '').split(/\n/).map(function (line) { return line.trim().split(/\s+/)[0]; }).filter(Boolean);
  }
  function ensureDeck(db, name) {
    name = String(name || 'API演示').trim() || 'API演示';
    if (!db.decks.some(function (d) { return d.name === name; })) {
      db.decks.push({ name: name, newCount: 0, learnCount: 0, reviewCount: 0 });
    }
    return name;
  }
  function ensureModel(db, name, fields) {
    name = String(name || '自定义字段').trim() || '自定义字段';
    var found = db.models.find(function (m) { return m.name === name && m.fields.join('\n') === fields.join('\n'); });
    if (found) return found;
    var base = name, i = 2;
    while (db.models.some(function (m) { return m.name === name; })) name = base + ' ' + (i++);
    var model = { id: db.nextModelId++, name: name, fields: fields };
    db.models.push(model);
    return model;
  }
  function addNote(db, model, values, deck, tags) {
    var note = { id: db.nextNoteId++, deck: ensureDeck(db, deck), modelId: model.id, tags: tags || '', values: values };
    db.notes.push(note);
    save(db);
    return note;
  }
  function refresh(db) {
    if (window.fillDecks) fillDecks(JSON.stringify(db.decks));
    if (window.setModelList) setModelList(JSON.stringify(db.models));
  }
  window.Android = {
    hideKeyboard: function () { if (document.activeElement) document.activeElement.blur(); },
    loadDecks: function () { refresh(load()); },
    loadModels: function () { var db = load(); setModelList(JSON.stringify(db.models)); },
    deckInfo: function (deckName) {
      var db = load();
      var notes = db.notes.filter(function (n) { return n.deck === deckName; });
      var counts = {};
      notes.forEach(function (n) { counts[n.modelId] = (counts[n.modelId] || 0) + 1; });
      var best = null;
      db.models.forEach(function (m) { if (!best || (counts[m.id] || 0) > (counts[best.id] || 0)) best = m; });
      var html = '<p>牌组：' + esc(deckName) + '，共 ' + notes.length + ' 条</p>';
      if (best && notes.length) {
        setCustomModel(JSON.stringify(best));
        html += '<p>已自动匹配结构类型：' + esc(best.name) + '（这个牌组里 ' + (counts[best.id] || 0) + ' 条，最多）</p>';
        html += "<table class='ftable'><tr><th>序号</th><th>字段</th><th>示例（第一条）</th></tr>";
        var first = notes.find(function (n) { return n.modelId === best.id; });
        best.fields.forEach(function (f, i) {
          html += '<tr><td>' + (i + 1) + '</td><td>' + esc(f) + '</td><td>' + esc(first ? first.values[i] : '') + '</td></tr>';
        });
        html += '</table>';
      }
      showInfo('牌组字段', html);
    },
    createModel: function (name, fieldsText) {
      var db = load();
      var model = ensureModel(db, name, fieldsOf(fieldsText));
      save(db); refresh(db); setCustomModel(JSON.stringify(model)); openFill();
    },
    addCard: function (front, back, deck, tags) {
      var db = load();
      var model = ensureModel(db, 'API演示基础', ['Front', 'Back']);
      var note = addNote(db, model, [front, back], deck, tags);
      refresh(db); showResult('加好了：编号 ' + note.id + '\n' + front + ' → ' + back + '\n牌组：' + note.deck);
    },
    addCardCustom: function (modelId, valuesJson, deck, tags) {
      var db = load();
      var model = db.models.find(function (m) { return String(m.id) === String(modelId); });
      if (!model) { showResult('失败：找不到结构类型'); return; }
      var values = JSON.parse(valuesJson);
      var note = addNote(db, model, values, deck, tags);
      refresh(db);
      showResult('加好了：编号 ' + note.id + '\n' + model.fields.map(function (f, i) { return f + '：' + (values[i] || ''); }).join('\n') + '\n牌组：' + note.deck);
    },
    createModelAndAdd: function (name, fieldsText, valuesJson, deck, tags) {
      var db = load();
      var model = ensureModel(db, name, fieldsOf(fieldsText));
      var values = JSON.parse(valuesJson);
      var note = addNote(db, model, values, deck, tags);
      refresh(db); setCustomModel(JSON.stringify(model));
      showResult('加好了：编号 ' + note.id + '\n牌组：' + note.deck);
    },
    listNotes: function (deckName, keyword, offset) {
      var db = load();
      var word = String(keyword || '').replace(/\(\*/g,'').replace(/\* or tag:\*[^)]*\)/g,'').replace(/\*/g,'').trim().toLowerCase();
      var all = db.notes.filter(function (n) {
        if (!word) return n.deck === deckName;
        var model = db.models.find(function (m) { return m.id === n.modelId; });
        var hay = (n.deck + ' ' + n.tags + ' ' + (model ? model.name : '') + ' ' + n.values.join(' ')).toLowerCase();
        return hay.indexOf(word) >= 0;
      });
      var page = all.slice(offset || 0, (offset || 0) + 100).map(function (n) {
        var title = n.values[0] || '';
        var sub = '';
        for (var i = 1; i < n.values.length; i++) if (n.values[i] && n.values[i] !== title) { sub = n.values[i]; break; }
        var model = db.models.find(function (m) { return m.id === n.modelId; });
        var metaParts = [];
        if (model) metaParts.push(model.name);
        if (n.tags) metaParts.push('标签 ' + n.tags);
        n.values.forEach(function (v, i) { if (i > 0 && v && v !== title && v !== sub) metaParts.push(v); });
        return { id: n.id, title: title, sub: sub, meta: metaParts.join(' · ').slice(0, 200) };
      });
      setNoteList(JSON.stringify({ total: all.length, offset: offset || 0, notes: page }));
    },
    getNote: function (noteId) {
      var db = load();
      var note = db.notes.find(function (n) { return String(n.id) === String(noteId); });
      if (!note) { showResult('没找到编号 ' + noteId); return; }
      var model = db.models.find(function (m) { return m.id === note.modelId; }) || { name: '', fields: [] };
      showNoteEditor(JSON.stringify({ id: note.id, model: model.name, tags: note.tags || '',
        fields: model.fields.map(function (f, i) { return { name: f, value: note.values[i] || '' }; }) }));
    },
    updateNoteFields: function (noteId, valuesJson, tags) {
      var db = load(); var note = db.notes.find(function (n) { return String(n.id) === String(noteId); });
      if (!note) { showResult('没找到编号 ' + noteId); return; }
      note.values = JSON.parse(valuesJson); note.tags = tags || ''; save(db);
      showResult('已保存编号 ' + noteId); afterNoteChange();
    },
    deleteNote: function (noteId) {
      var db = load(); db.notes = db.notes.filter(function (n) { return String(n.id) !== String(noteId); });
      save(db); showResult('已删除编号 ' + noteId); afterNoteChange();
    }
  };
  window.addEventListener('load', function () { refresh(load()); });
})();
