const store = require('../../utils/data.js');
const app = getApp();

function emptyReqMap() {
  var map = {};
  store.FACTIONS.forEach(function (f) { map[f.id] = false; });
  return map;
}

Page({
  data: {
    topPad: 32,
    factions: store.FACTIONS,
    list: [],
    dialogOpen: false,
    dialogTitle: '新增打法',
    editingId: '',
    player: '',
    name: '',
    playerErr: false,
    nameErr: false,
    reqMap: {},
    pendingImg: '',
    confirmOpen: false,
    confirmText: '',
    pendingId: ''
  },

  onLoad: function () {
    var bar = (app.globalData && app.globalData.statusBarHeight) || 20;
    this.setData({ topPad: bar + 8 });
    this.refresh();
  },

  onShow: function () {
    this.refresh();
  },

  refresh: function () {
    this.strategies = store.load();
    var list = this.strategies.map(function (s) {
      return {
        id: s.id,
        name: store.displayName(s),
        img: s.img || '',
        chips: s.req.map(function (id) { return { id: id, label: store.labelOf(id) }; })
      };
    });
    this.setData({ list: list });
  },

  goBack: function () {
    wx.navigateBack({
      fail: function () {
        wx.reLaunch({ url: '/pages/index/index' });
      }
    });
  },

  /* ---------------- 新增 / 编辑 ---------------- */
  openAdd: function () {
    try { wx.vibrateShort({ type: 'light' }); } catch (e) {}
    this.setData({
      dialogOpen: true,
      dialogTitle: '新增打法',
      editingId: '',
      player: '',
      name: '',
      playerErr: false,
      nameErr: false,
      reqMap: emptyReqMap(),
      pendingImg: ''
    });
    this.originalImg = '';
  },

  onEdit: function (e) {
    var id = e.currentTarget.dataset.id;
    var s = null;
    for (var i = 0; i < this.strategies.length; i++) {
      if (this.strategies[i].id === id) { s = this.strategies[i]; break; }
    }
    if (!s) return;
    var map = emptyReqMap();
    s.req.forEach(function (rid) { map[rid] = true; });
    this.setData({
      dialogOpen: true,
      dialogTitle: '编辑打法',
      editingId: s.id,
      player: s.player,
      name: s.name,
      playerErr: false,
      nameErr: false,
      reqMap: map,
      pendingImg: s.img || ''
    });
    this.originalImg = s.img || '';
  },

  closeDialog: function () {
    var keep = this.originalImg || '';
    var img = this.data.pendingImg;
    if (img && img !== keep && !this.isUsed(img)) store.dropFile(img);
    this.setData({ dialogOpen: false });
  },

  /* ---------------- 配图 ---------------- */
  isUsed: function (path) {
    if (!path) return false;
    var editing = this.data.editingId;
    var all = this.strategies || [];
    for (var i = 0; i < all.length; i++) {
      if (all[i].id !== editing && all[i].img === path) return true;
    }
    return false;
  },

  onPickImage: function () {
    var self = this;
    wx.chooseMedia({
      count: 1,
      mediaType: ['image'],
      sizeType: ['compressed'],
      sourceType: ['album', 'camera'],
      success: function (res) {
        var f = res.tempFiles && res.tempFiles[0];
        if (!f || !f.tempFilePath) return;
        var src = f.tempFilePath;
        wx.compressImage({
          src: src,
          quality: 80,
          success: function (r) { self.keepImage(r.tempFilePath || src); },
          fail: function () { self.keepImage(src); }
        });
      },
      fail: function (err) {
        var msg = (err && err.errMsg) || '';
        if (msg.indexOf('cancel') >= 0) return;   // 用户自己取消，不打扰
        if (msg.indexOf('privacy') >= 0 || msg.indexOf('scope') >= 0 || msg.indexOf('auth') >= 0) {
          wx.showModal({
            title: '需要相册权限',
            content: '首次使用要先同意《用户隐私保护指引》。如果没看到弹窗，点右上角「…」→ 设置，把「添加到相册」或相册权限打开再试。',
            showCancel: false,
            confirmText: '知道了'
          });
          return;
        }
        wx.showToast({ title: '打不开相册，请检查权限', icon: 'none' });
      }
    });
  },

  // 把临时文件转存到本地，保证下次打开还在
  keepImage: function (tmpPath) {
    var self = this;
    wx.getFileSystemManager().saveFile({
      tempFilePath: tmpPath,
      success: function (r) {
        self.applyImage(r.savedFilePath);
      },
      fail: function () {
        wx.showToast({ title: '图片保存失败，换个小的试试', icon: 'none' });
      }
    });
  },

  applyImage: function (path) {
    var old = this.data.pendingImg;
    this.setData({ pendingImg: path });
    if (old && old !== path && old !== (this.originalImg || '') && !this.isUsed(old)) {
      store.dropFile(old);
    }
    try { wx.vibrateShort({ type: 'light' }); } catch (e) {}
  },

  onRemoveImage: function () {
    var img = this.data.pendingImg;
    this.setData({ pendingImg: '' });
    if (img && img !== (this.originalImg || '') && !this.isUsed(img)) store.dropFile(img);
  },

  onPreview: function (e) {
    var img = e.currentTarget.dataset.img;
    if (!img) return;
    store.previewAny(img);
  },

  onPlayerInput: function (e) {
    this.setData({ player: e.detail.value, playerErr: false });
  },

  onNameInput: function (e) {
    this.setData({ name: e.detail.value, nameErr: false });
  },

  onReq: function (e) {
    var id = e.currentTarget.dataset.id;
    var map = this.data.reqMap;
    map[id] = !map[id];
    if (map[id]) {
      try { wx.vibrateShort({ type: 'light' }); } catch (err) {}
    }
    this.setData({ reqMap: map });
  },

  onSave: function () {
    var player = (this.data.player || '').trim();
    var name = (this.data.name || '').trim();
    var playerErr = !player;
    var nameErr = !name;
    this.setData({ playerErr: playerErr, nameErr: nameErr });
    if (playerErr || nameErr) return;

    var map = this.data.reqMap;
    var req = store.FACTIONS.filter(function (f) { return map[f.id]; }).map(function (f) { return f.id; });

    var list = this.strategies || store.load();
    var editingId = this.data.editingId;
    var found = false;

    var img = this.data.pendingImg || '';
    var oldImg = this.originalImg || '';

    if (editingId) {
      for (var i = 0; i < list.length; i++) {
        if (list[i].id === editingId) {
          list[i].player = player;
          list[i].name = name;
          list[i].req = req;
          list[i].img = img;
          found = true;
          break;
        }
      }
    }
    if (!found) {
      list.push({ id: store.uid(), player: player, name: name, req: req, img: img });
    }

    store.save(list);
    // 换了图或移除了旧图，旧文件就没用了
    if (oldImg && oldImg !== img && !this.isUsed(oldImg)) store.dropFile(oldImg);
    this.originalImg = img;
    try { wx.vibrateShort({ type: 'light' }); } catch (e) {}
    this.setData({ dialogOpen: false });
    this.refresh();
  },

  /* ---------------- 删除 ---------------- */
  onDel: function (e) {
    var id = e.currentTarget.dataset.id;
    var target = null;
    for (var i = 0; i < this.strategies.length; i++) {
      if (this.strategies[i].id === id) { target = this.strategies[i]; break; }
    }
    if (!target) return;
    this.setData({
      confirmOpen: true,
      pendingId: id,
      confirmText: '确定删除「' + store.displayName(target) + '」吗？删除后不可恢复。'
    });
  },

  closeConfirm: function () {
    this.setData({ confirmOpen: false, pendingId: '' });
  },

  onDelete: function () {
    var id = this.data.pendingId;
    var removed = null;
    var list = (this.strategies || []).filter(function (s) {
      if (s.id === id) { removed = s; return false; }
      return true;
    });
    store.save(list);
    if (removed && removed.img) store.dropFile(removed.img);
    this.setData({ confirmOpen: false, pendingId: '' });
    this.refresh();
  }
});
