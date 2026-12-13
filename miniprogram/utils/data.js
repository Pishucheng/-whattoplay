// utils/data.js —— 阵营、默认打法、存储与筛选逻辑
const KEY = 'whattoplay_v1';
const VER_KEY = 'whattoplay_seedver';
const SEED_VER = '3';

const FACTIONS = [
  { id: 'sanfen',   label: '三分',   cls: 'c-sanfen' },
  { id: 'jianmu',   label: '建木',   cls: 'c-jianmu' },
  { id: 'dahe',     label: '大河',   cls: 'c-dahe' },
  { id: 'zhulu',    label: '逐鹿',   cls: 'c-zhulu' },
  { id: 'riluohai', label: '日落海', cls: 'c-riluohai' },
  { id: 'heluo',    label: '河洛',   cls: 'c-heluo' }
];

const BY_ID = {};
FACTIONS.forEach(function (f) { BY_ID[f.id] = f; });

function uid() {
  return 's_' + Date.now().toString(36) + Math.random().toString(36).slice(2, 8);
}

// 内置的 9 套打法，配图在包内 /images 目录
function seed() {
  return [
    { id: 'p1', player: '庄小鱼', name: '无阵营',     req: [],                   img: '/images/p1.jpg' },
    { id: 'p2', player: '班叔',   name: '万爆守约',   req: ['heluo', 'riluohai'], img: '/images/p2.jpg' },
    { id: 'p3', player: '昭君',   name: '九五至尊',   req: ['sanfen', 'dahe'],    img: '/images/p3.jpg' },
    { id: 'p4', player: '班叔',   name: '药瓶流',     req: ['zhulu'],             img: '/images/p4.jpg' },
    { id: 'p5', player: '太乙',   name: '盘古坐飞机', req: ['jianmu'],            img: '/images/p5.jpg' },
    { id: 'p6', player: '姜导',   name: '激发周瑜',   req: ['sanfen', 'dahe'],    img: '/images/p6.jpg' },
    { id: 'p7', player: '嫦小娥', name: '建木双C',    req: ['jianmu'],            img: '/images/p7.jpg' },
    { id: 'p8', player: '阿离',   name: '伞妲己',     req: ['heluo', 'jianmu'],   img: '/images/p8.jpg' },
    { id: 'p9', player: '香香',   name: '低价建木',   req: ['jianmu'],            img: '/images/p9.jpg' }
  ];
}

function normalize(list) {
  if (!Array.isArray(list)) return seed();
  var out = [];
  for (var i = 0; i < list.length; i++) {
    var s = list[i];
    if (!s || !s.player || !s.name) continue;
    var req = [];
    var r = s.req || [];
    for (var j = 0; j < r.length; j++) {
      if (BY_ID[r[j]]) req.push(r[j]);
    }
    out.push({
      id: s.id || uid(),
      player: String(s.player),
      name: String(s.name),
      req: req,
      img: typeof s.img === 'string' ? s.img : ''
    });
  }
  return out;
}

function load() {
  try {
    var raw = wx.getStorageSync(KEY);
    var list = raw ? normalize(typeof raw === 'string' ? JSON.parse(raw) : raw) : null;
    var ver = wx.getStorageSync(VER_KEY);

    if (!list || !list.length) {
      var fresh = seed();
      wx.setStorageSync(KEY, fresh);
      wx.setStorageSync(VER_KEY, SEED_VER);
      return fresh;
    }

    if (ver !== SEED_VER) {
      var next;
      if (!ver) {
        // 旧版（内置打法还没有 id、也没有配图）一次性重建
        next = seed();
      } else {
        // 以后再加新打法：预设更新，自己加的全部保留排在后面
        var presetIds = {};
        seed().forEach(function (s) { presetIds[s.id] = true; });
        var mine = list.filter(function (s) { return !presetIds[s.id]; });
        next = seed().concat(mine);
      }
      wx.setStorageSync(KEY, next);
      wx.setStorageSync(VER_KEY, SEED_VER);
      return next;
    }

    return list;
  } catch (e) {
    return seed();
  }
}

function save(list) {
  try {
    wx.setStorageSync(KEY, list);
  } catch (e) {}
}

// 删除本地文件（配图），失败忽略
function dropFile(path) {
  if (!path || path.indexOf('wxfile://') !== 0) return;
  try {
    wx.getFileSystemManager().unlink({ filePath: path, fail: function () {} });
  } catch (e) {}
}

function displayName(s) {
  return s.player + ' · ' + s.name;
}

function labelOf(id) {
  return BY_ID[id] ? BY_ID[id].label : '';
}

// 被禁阵营 -> 可玩 / 不可玩
function filterResult(banned, strategies) {
  var playable = [];
  var blocked = [];
  strategies.forEach(function (s) {
    var hits = [];
    s.req.forEach(function (id) {
      if (banned.indexOf(id) >= 0 && BY_ID[id]) hits.push(BY_ID[id].label);
    });
    if (hits.length) {
      blocked.push({ strategy: s, reason: '因为 ' + hits.join('、') + ' 被禁' });
    } else {
      playable.push(s);
    }
  });
  return { playable: playable, blocked: blocked };
}

// 包内图片是相对包根路径，previewImage 需要一个可用的本地路径
function previewAny(path) {
  if (!path) return;
  if (/^(https?:|wxfile:|file:)/.test(path)) {
    wx.previewImage({ urls: [path], current: path });
    return;
  }
  wx.getImageInfo({
    src: path,
    success: function (res) {
      wx.previewImage({ urls: [res.path], current: res.path });
    },
    fail: function () {
      wx.previewImage({ urls: [path], current: path });
    }
  });
}

module.exports = {
  FACTIONS: FACTIONS,
  BY_ID: BY_ID,
  uid: uid,
  load: load,
  save: save,
  dropFile: dropFile,
  displayName: displayName,
  labelOf: labelOf,
  filterResult: filterResult,
  previewAny: previewAny
};
