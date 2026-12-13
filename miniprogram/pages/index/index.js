const store = require('../../utils/data.js');
const app = getApp();

Page({
  data: {
    topPad: 32,
    factions: store.FACTIONS,
    onMap: {},
    selected: [],
    canConfirm: false,
    sheetMounted: false,
    sheetOpen: false,
    bannedChips: [],
    playables: [],
    blockeds: [],
    dragStyle: '',
    scrollH: 0
  },

  onLoad: function () {
    var bar = (app.globalData && app.globalData.statusBarHeight) || 20;
    var onMap = {};
    store.FACTIONS.forEach(function (f) { onMap[f.id] = false; });
    this.strategies = store.load();
    this.setData({
      topPad: bar + 22,
      onMap: onMap
    });
  },

  onShow: function () {
    this.strategies = store.load();
  },

  /* ---------------- 选择阵营 ---------------- */
  onToggle: function (e) {
    var id = e.currentTarget.dataset.id;
    var selected = this.data.selected.slice();
    var idx = selected.indexOf(id);
    if (idx >= 0) {
      selected.splice(idx, 1);
    } else {
      selected.push(id);
      if (selected.length > 2) selected.shift();
      wx.vibrateShort({ type: 'light' });
    }
    var onMap = {};
    store.FACTIONS.forEach(function (f) {
      onMap[f.id] = selected.indexOf(f.id) >= 0;
    });
    this.setData({
      selected: selected,
      onMap: onMap,
      canConfirm: selected.length === 2
    });
  },

  /* ---------------- 结果面板 ---------------- */
  onConfirm: function () {
    if (this.data.selected.length !== 2) return;
    wx.vibrateShort({ type: 'light' });

    var banned = this.data.selected.slice();
    var res = store.filterResult(banned, this.strategies || store.load());

    var bannedChips = banned.map(function (id) {
      return { id: id, label: store.labelOf(id) };
    });

    var playables = res.playable.map(function (s) {
      return {
        id: s.id,
        name: store.displayName(s),
        img: s.img || '',
        chips: s.req.map(function (rid) { return { id: rid, label: store.labelOf(rid) }; })
      };
    });

    var blockeds = res.blocked.map(function (b) {
      return {
        id: b.strategy.id,
        name: store.displayName(b.strategy),
        reason: b.reason
      };
    });

    this.setData({
      sheetMounted: true,
      sheetOpen: false,
      dragStyle: '',
      scrollH: 0,
      bannedChips: bannedChips,
      playables: playables,
      blockeds: blockeds
    });

    var self = this;
    setTimeout(function () {
      self.setData({ sheetOpen: true });
      self.measureSheet();
    }, 30);

    // 内容高度 -> scroll-view 高度（最多 52vh）
    var info = wx.getWindowInfo ? wx.getWindowInfo() : wx.getSystemInfoSync();
    setTimeout(function () {
      wx.createSelectorQuery()
        .select('#sheetInner')
        .boundingClientRect(function (rect) {
          if (!rect) return;
          var max = (info.windowHeight || 667) * 0.52;
          self.setData({ scrollH: Math.min(Math.ceil(rect.height), Math.ceil(max)) });
        })
        .exec();
    }, 80);
  },

  measureSheet: function () {
    var self = this;
    wx.createSelectorQuery()
      .select('.sheet')
      .boundingClientRect(function (rect) {
        if (rect) self.sheetHeight = rect.height;
      })
      .exec();
  },

  closeSheet: function () {
    var self = this;
    this.setData({ sheetOpen: false, dragStyle: '' });
    setTimeout(function () {
      self.setData({ sheetMounted: false });
    }, 280);
  },

  reselect: function () {
    var self = this;
    this.closeSheet();
    setTimeout(function () {
      var onMap = {};
      store.FACTIONS.forEach(function (f) { onMap[f.id] = false; });
      self.setData({ selected: [], onMap: onMap, canConfirm: false });
    }, 280);
  },

  /* ---------------- 下拉关闭 ---------------- */
  onDragStart: function (e) {
    this.startY = e.touches[0].clientY;
    this.lastY = this.startY;
    this.lastT = Date.now();
    this.vy = 0;
    this.dragDy = 0;
    this.dragging = true;
  },

  onDragMove: function (e) {
    if (!this.dragging) return;
    var y = e.touches[0].clientY;
    var dy = Math.max(0, y - this.startY);
    var now = Date.now();
    var dt = now - this.lastT;
    if (dt > 0) {
      this.vy = this.vy * 0.7 + ((y - this.lastY) / dt * 1000) * 0.3;
      this.lastY = y;
      this.lastT = now;
    }
    this.dragDy = dy;
    this.setData({
      dragStyle: 'transform: translateY(' + dy + 'px); transition: none;'
    });
  },

  onDragEnd: function () {
    if (!this.dragging) return;
    this.dragging = false;
    var dy = this.dragDy || 0;
    var h = this.sheetHeight || 480;

    if (dy > h * 0.28 || this.vy > 2200) {
      this.closeSheet();
      return;
    }
    var self = this;
    this.setData({
      dragStyle: 'transform: translateY(0px); transition: transform 0.4s cubic-bezier(0.22, 1.02, 0.36, 1);'
    });
    setTimeout(function () {
      if (!self.dragging) self.setData({ dragStyle: '' });
    }, 400);
  },

  onPreviewImg: function (e) {
    var img = e.currentTarget.dataset.img;
    if (!img) return;
    store.previewAny(img);
  },

  /* ---------------- 其他 ---------------- */
  goManage: function () {
    wx.navigateTo({ url: '/pages/manage/manage' });
  },

  onShareAppMessage: function () {
    return {
      title: '这把玩什么阵容 · 禁完这两个阵营还能玩什么',
      path: '/pages/index/index'
    };
  },

  onShareTimeline: function () {
    return { title: '这把玩什么阵容 · 禁完这两个阵营还能玩什么' };
  }
});
