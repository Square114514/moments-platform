/*!
 * iconfont-inline.js — drop-in replacement (no document.write)
 * 用法：<script src="iconfont-inline.js" data-injectcss></script>
 * 可选：加 data-disable-injectsvg 阻止自动插入
 */

// 注：本文件代码由AI修复
(function (win) {
  var doc = win.document;

  // === 1) 你的 SVG 内容（保持与原文件一致） ==========================
  // 优先使用外部预设 window._iconfont_svg_string_，否则使用内置常量。
  var SVG_STRING =
    win._iconfont_svg_string_ ||
    '<svg><symbol id="icon-shouye" viewBox="0 0 1024 1024"><path d="M969.6 502.4l-118.4-112-323.2-300.8c-9.6-9.6-22.4-9.6-32 0l-313.6 297.6c-3.2 3.2-6.4 6.4-9.6 9.6l-118.4 112c-9.6 9.6-9.6 22.4 0 32s22.4 9.6 32 0l83.2-80 0 393.6c0 48 41.6 89.6 92.8 89.6l83.2 0c38.4 0 70.4-28.8 70.4-67.2l0-217.6 99.2 0 99.2 0 0 217.6c0 35.2 32 67.2 70.4 67.2l83.2 0c51.2 0 92.8-38.4 92.8-89.6l0-396.8 80 73.6c9.6 9.6 22.4 9.6 32 0C979.2 524.8 979.2 512 969.6 502.4zM809.6 857.6c0 25.6-19.2 44.8-44.8 44.8l-83.2 0c-12.8 0-22.4-9.6-22.4-22.4L659.2 640c0-12.8-9.6-22.4-22.4-22.4l-121.6 0-121.6 0c-12.8 0-22.4 9.6-22.4 22.4l0 240c0 12.8-9.6 22.4-22.4 22.4l-83.2 0c-25.6 0-44.8-19.2-44.8-44.8l0-438.4 294.4-281.6 294.4 281.6L809.6 857.6z"  ></path></symbol><symbol id="icon-quanxianguanli" viewBox="0 0 1024 1024"><path d="M936.91319 88.823861a27.370771 27.370771 0 0 0-18.982318-7.167597c-277.055212 6.143655-388.231738-75.417303-388.704327-75.889892a27.213241 27.213241 0 0 0-33.435661 0c-1.535914 0-104.442135 75.811128-359.285671 75.811127-9.806219 0-20.085026 0-30.954569-0.472589a25.401651 25.401651 0 0 0-18.50973 7.167598 26.583123 26.583123 0 0 0-8.270305 18.903554v372.557541c0 4.135152-5.198477 405.835672 424.699844 543.162114a22.251058 22.251058 0 0 0 8.270305 1.063325c2.756768-0.078765 5.552919-0.393824 8.270305-1.063325C935.337894 893.760815 944.592759 484.93208 945.183495 480.324339V107.294209a28.434096 28.434096 0 0 0-8.270305-18.470348z m-45.801735 45.014088v346.368242c0 3.623181-10.239425 370.430891-379.370697 490.389694-384.096585-126.96887-379.961433-474.991174-379.961433-489.798957v-346.958979h4.135152c218.848019 0 333.096372-51.669714 375.235545-76.795688 42.729908 25.125974 156.505673 76.795688 375.235544 76.795688h4.725889z" fill="#939393" ></path><path d="M679.470416 452.953568h-29.576185V393.761815A118.462271 118.462271 0 0 0 531.786401 275.73275a118.462271 118.462271 0 0 0-118.107829 118.068447V452.953568h-29.65495a29.694333 29.694333 0 0 0-29.576185 29.536803v236.294423a29.694333 29.694333 0 0 0 29.536803 29.576186h295.368029a29.694333 29.694333 0 0 0 29.536803-29.536803v-236.294424a29.418656 29.418656 0 0 0-29.418656-29.536803zM457.905012 393.761815c0-41.312142 32.451101-73.842007 73.881389-73.842007 41.469671 0 73.88139 32.411718 73.88139 73.842007V452.953568H457.905012V393.879962z m206.75762 310.057666H398.792023v-206.718238h265.870609v206.75762z" fill="#939393" ></path><path d="M512.095199 512.027174c-22.369205 0-39.500551 20.47885-39.500551 47.298267 0 16.934434 7.482657 32.529866 19.691202 40.997082v45.683589c0 12.996193 8.821658 23.550678 19.691202 23.550678s19.691202-10.554484 19.691202-23.59006v-45.644207c11.893486-7.797716 19.691202-23.550678 19.691202-40.997082 0.118147-26.780035-17.013198-47.298267-39.264257-47.298267z" fill="#939393" ></path></symbol><symbol id="icon-zhankai3" viewBox="0 0 1024 1024"><path d="M64 960L960 960c38.4 0 64-25.6 64-64s-25.6-64-64-64l-896 0c-38.4 0-64 25.6-64 64s25.6 64 64 64zM960 576l-512 0c-38.4 0-64 25.6-64 64s25.6 64 64 64L960 704c38.4 0 64-25.6 64-64s-25.6-64-64-64z m0-256l-512 0c-38.4 0-64 25.6-64 64s25.6 64 64 64L960 448c38.4 0 64-25.6 64-64s-25.6-64-64-64z m-896-128L960 192c38.4 0 64-25.6 64-64s-25.6-64-64-64l-896 0c-38.4 0-64 25.6-64 64s25.6 64 64 64z m140.8 166.4l-172.8 128c-19.2 12.8-19.2 38.4 0 51.2l172.8 128c19.2 12.8 51.2 0 51.2-25.6l0-256c0-25.6-32-38.4-51.2-25.6z"  ></path></symbol></svg>';

  // === 2) 读取脚本标签上的配置 ==========================
  var script =
    doc.currentScript ||
    (function () {
      var s = doc.getElementsByTagName('script');
      return s[s.length - 1];
    })();

  var injectCss = !!(script && script.hasAttribute('data-injectcss'));
  var disableInjectSvg = !!(script && script.hasAttribute('data-disable-injectsvg'));

  // === 3) 注入 CSS（替代 document.write） =================
  if (injectCss && !win.__iconfont__svg__cssinject__) {
    win.__iconfont__svg__cssinject__ = true;
    try {
      var style = doc.createElement('style');
      style.setAttribute('data-iconfont', 'true');
      style.textContent =
        '.svgfont{display:inline-block;width:1em;height:1em;fill:currentColor;vertical-align:-0.1em;font-size:16px;}';
      (doc.head || doc.getElementsByTagName('head')[0]).appendChild(style);
    } catch (err) {
      if (win.console) console.warn('[iconfont] inject css failed:', err);
    }
  }

  if (disableInjectSvg) return;

  // === 4) 注入 SVG（防重复 + 兼容 defer/async/module） ==========
  var ROOT_ID = '__iconfont__svg__root__';

  function injectSvg() {
    if (!SVG_STRING) return;
    if (doc.getElementById(ROOT_ID)) return;

    var container = doc.createElement('div');
    container.innerHTML = SVG_STRING;
    var svg = container.getElementsByTagName('svg')[0];
    if (!svg) return;

    svg.setAttribute('aria-hidden', 'true');
    svg.style.position = 'absolute';
    svg.style.width = 0;
    svg.style.height = 0;
    svg.style.overflow = 'hidden';
    svg.id = ROOT_ID;

    var body = doc.body;
    if (body.firstChild) body.insertBefore(svg, body.firstChild);
    else body.appendChild(svg);
  }

  if (doc.readyState === 'complete' || doc.readyState === 'interactive') {
    setTimeout(injectSvg, 0);
  } else {
    doc.addEventListener('DOMContentLoaded', injectSvg, false);
  }
})(window);
