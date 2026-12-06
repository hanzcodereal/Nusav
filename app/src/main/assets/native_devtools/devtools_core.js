(function () {
  var existingRoot = document.getElementById('native-devtools-root');
  if (window.__NATIVE_DEVTOOLS_INSTALLED__ && existingRoot) {
    if (existingRoot.style.display === 'none' || existingRoot.style.height === '35px') {
      existingRoot.style.display = 'flex';
      existingRoot.style.height = '55vh';
      if (window.AndroidBridge && window.AndroidBridge.onDevToolsStateChanged) {
        window.AndroidBridge.onDevToolsStateChanged(true);
      }
    } else {
      existingRoot.style.display = 'none';
      if (window.AndroidBridge && window.AndroidBridge.onDevToolsStateChanged) {
        window.AndroidBridge.onDevToolsStateChanged(false);
      }
    }
    return;
  }

  window.__NATIVE_DEVTOOLS_INSTALLED__ = true;

  function notifyAndroid(isOpen) {
    try {
      if (window.AndroidBridge && window.AndroidBridge.onDevToolsStateChanged) {
        window.AndroidBridge.onDevToolsStateChanged(!!isOpen);
      }
    } catch (e) {}
  }

  function clearNode(node) {
    while (node && node.firstChild) {
      node.removeChild(node.firstChild);
    }
  }

  function h(tag, attrs, children) {
    var el = document.createElement(tag);
    if (attrs) {
      Object.keys(attrs).forEach(function (k) {
        if (k === 'className') el.className = attrs[k];
        else if (k === 'text') el.textContent = attrs[k];
        else if (k === 'style' && typeof attrs[k] === 'object') {
          Object.assign(el.style, attrs[k]);
        } else if (k.indexOf('on') === 0 && typeof attrs[k] === 'function') {
          el.addEventListener(k.slice(2).toLowerCase(), attrs[k]);
        } else {
          el.setAttribute(k, attrs[k]);
        }
      });
    }
    if (children !== undefined && children !== null) {
      var arr = Array.isArray(children) ? children : [children];
      arr.forEach(function (c) {
        if (c === null || c === undefined) return;
        if (typeof c === 'string' || typeof c === 'number') {
          el.appendChild(document.createTextNode(String(c)));
        } else {
          el.appendChild(c);
        }
      });
    }
    return el;
  }

  var Utils = {
    formatDuration: function (ms) {
      if (ms < 1000) return ms + 'ms';
      return (ms / 1000).toFixed(2) + 's';
    },
    generateId: function () {
      return Math.random().toString(36).substring(2, 11);
    }
  };

  var DevTools = {
    activeTab: 'elements',
    networkLogs: [],
    consoleLogs: [],
    config: {
      theme: 'dark',
      fontSize: 12,
      maxConsoleEntries: 500,
      showTimestamps: true,
      networkFilter: 'all'
    },

    init: function () {
      this.setupConsoleInterceptor();
      this.setupNetworkInterceptor();
      this.createUI();
      this.bindEvents();
      notifyAndroid(true);
    },

    setupConsoleInterceptor: function () {
      var self = this;
      if (window.__NDT_CONSOLE_HOOKED__) return;
      window.__NDT_CONSOLE_HOOKED__ = true;

      var originalConsole = {
        log: console.log,
        warn: console.warn,
        error: console.error,
        info: console.info,
        debug: console.debug
      };

      ['log', 'warn', 'error', 'info', 'debug'].forEach(function (method) {
        console[method] = function () {
          var args = Array.prototype.slice.call(arguments);
          try { originalConsole[method].apply(console, args); } catch (e) {}
          var formatted = args.map(function (arg) {
            if (arg === null) return 'null';
            if (arg === undefined) return 'undefined';
            if (typeof arg === 'object') {
              try { return JSON.stringify(arg, null, 2); } catch (e) { return String(arg); }
            }
            return String(arg);
          }).join(' ');
          var last = self.consoleLogs[self.consoleLogs.length - 1];
          if (last && last.type === method && last.message === formatted) {
            last.count++;
          } else {
            self.consoleLogs.push({
              type: method,
              time: new Date().toLocaleTimeString(),
              message: formatted,
              count: 1
            });
          }
          if (self.consoleLogs.length > self.config.maxConsoleEntries) {
            self.consoleLogs.shift();
          }
          self.updateBadges();
          if (self.activeTab === 'console') self.renderConsole();
        };
      });

      window.addEventListener('error', function (e) {
        console.error('Uncaught Error: ' + e.message + ' at ' + e.filename + ':' + e.lineno);
      });
      window.addEventListener('unhandledrejection', function (e) {
        console.error('Unhandled Promise Rejection: ' + e.reason);
      });
    },

    setupNetworkInterceptor: function () {
      var self = this;
      if (window.__NDT_NET_HOOKED__) return;
      window.__NDT_NET_HOOKED__ = true;

      var origOpen = XMLHttpRequest.prototype.open;
      var origSend = XMLHttpRequest.prototype.send;
      XMLHttpRequest.prototype.open = function (method, url) {
        this._method = method;
        this._url = url;
        this._startTime = Date.now();
        return origOpen.apply(this, arguments);
      };
      XMLHttpRequest.prototype.send = function (body) {
        var xhr = this;
        var logEntry = {
          id: Utils.generateId(),
          method: xhr._method || 'GET',
          url: String(xhr._url || ''),
          type: 'xhr',
          status: 'Pending...',
          duration: '0ms',
          reqBody: body,
          resBody: '',
          startTime: xhr._startTime || Date.now()
        };
        self.networkLogs.push(logEntry);
        self.updateBadges();
        xhr.addEventListener('load', function () {
          logEntry.status = xhr.status;
          logEntry.duration = Utils.formatDuration(Date.now() - logEntry.startTime);
          try { logEntry.resBody = xhr.responseText; } catch (e) {}
          if (self.activeTab === 'network') self.renderNetwork();
        });
        xhr.addEventListener('error', function () {
          logEntry.status = 'Failed';
          logEntry.duration = Utils.formatDuration(Date.now() - logEntry.startTime);
          if (self.activeTab === 'network') self.renderNetwork();
        });
        return origSend.apply(this, arguments);
      };

      if (window.fetch) {
        var origFetch = window.fetch;
        window.fetch = function (input, init) {
          var startTime = Date.now();
          var url = typeof input === 'string' ? input : (input && input.url ? input.url : '');
          var method = (init && init.method) || 'GET';
          var logEntry = {
            id: Utils.generateId(),
            method: method,
            url: url,
            type: 'fetch',
            status: 'Pending...',
            duration: '0ms',
            reqBody: init ? init.body : null,
            resBody: '',
            startTime: startTime
          };
          self.networkLogs.push(logEntry);
          self.updateBadges();
          return origFetch.apply(this, arguments).then(function (response) {
            var clone = response.clone();
            logEntry.status = response.status;
            logEntry.duration = Utils.formatDuration(Date.now() - startTime);
            clone.text().then(function (text) {
              logEntry.resBody = text;
              if (self.activeTab === 'network') self.renderNetwork();
            }).catch(function () {});
            return response;
          }).catch(function (err) {
            logEntry.status = 'Failed';
            logEntry.duration = Utils.formatDuration(Date.now() - startTime);
            if (self.activeTab === 'network') self.renderNetwork();
            throw err;
          });
        };
      }
    },

    createUI: function () {
      if (document.getElementById('native-devtools-root')) return;

      if (!document.getElementById('ndt-style-tag')) {
        var style = document.createElement('style');
        style.id = 'ndt-style-tag';
        style.textContent =
          ':root{--ndt-bg:#111113;--ndt-surface:#18181B;--ndt-border:#27272A;--ndt-text:#F4F4F5;--ndt-text-dim:#A1A1AA;--ndt-accent:#10B981;--ndt-accent2:#34D399;--ndt-success:#10B981;--ndt-warning:#F59E0B;--ndt-error:#EF4444;--ndt-font:"JetBrains Mono","Fira Code",Consolas,monospace;}' +
          '#native-devtools-root{position:fixed;bottom:0;left:0;right:0;height:56vh;background:var(--ndt-bg);color:var(--ndt-text);font-family:var(--ndt-font);font-size:12px;z-index:2147483647;display:flex;flex-direction:column;border-top:1px solid var(--ndt-border);border-radius:12px 12px 0 0;overflow:hidden;box-shadow:0 -4px 20px rgba(0,0,0,0.45);transition:height 0.2s ease;overscroll-behavior:contain;}' +
          '.ndt-header{display:flex;align-items:center;background:var(--ndt-surface);border-bottom:1px solid var(--ndt-border);overflow-x:auto;user-select:none;flex-shrink:0;padding:6px 8px;gap:4px;}' +
          '.ndt-tab{padding:5px 10px;cursor:pointer;border-radius:6px;color:var(--ndt-text-dim);font-weight:600;white-space:nowrap;font-size:11px;letter-spacing:0.2px;transition:all 0.15s ease;}' +
          '.ndt-tab.active{color:#052E16;background:var(--ndt-accent);}' +
          '.ndt-body{flex:1;overflow-y:auto;overflow-x:auto;padding:12px;overscroll-behavior:contain;-webkit-overflow-scrolling:touch;}' +
          '.ndt-actions{display:flex;margin-left:auto;align-items:center;padding-right:8px;gap:4px;}' +
          '.ndt-btn{background:var(--ndt-surface);border:1px solid var(--ndt-border);color:var(--ndt-text);padding:4px 10px;border-radius:6px;cursor:pointer;font-size:11px;}' +
          '.ndt-log{padding:4px 6px;border-bottom:1px solid #21262d;word-break:break-all;}' +
          '.ndt-log.error{color:var(--ndt-error);background:rgba(255,123,114,0.08);}' +
          '.ndt-log.warn{color:var(--ndt-warning);background:rgba(210,153,34,0.08);}' +
          '.ndt-log.info{color:var(--ndt-accent);}' +
          '.ndt-input-bar{display:flex;border-top:1px solid var(--ndt-border);flex-shrink:0;}' +
          '.ndt-input{flex:1;background:var(--ndt-bg);border:none;color:#4af626;padding:8px;outline:none;font-family:var(--ndt-font);font-size:12px;}' +
          '.ndt-badge{display:inline-block;background:var(--ndt-accent);color:#000;font-size:10px;padding:1px 5px;border-radius:10px;margin-left:4px;font-weight:bold;}' +
          '.ndt-filter-bar{display:flex;gap:6px;padding:6px 0;border-bottom:1px solid var(--ndt-border);margin-bottom:8px;flex-wrap:wrap;align-items:center;}' +
          '.ndt-filter-btn{padding:3px 8px;border-radius:4px;cursor:pointer;font-size:10px;border:1px solid var(--ndt-border);background:transparent;color:var(--ndt-text-dim);}' +
          '.ndt-filter-btn.active{background:var(--ndt-accent);color:#000;border-color:var(--ndt-accent);}' +
          '.ndt-search{flex:1;min-width:80px;background:var(--ndt-bg);border:1px solid var(--ndt-border);color:var(--ndt-text);padding:4px 8px;border-radius:4px;font-family:var(--ndt-font);font-size:11px;outline:none;}' +
          '.ndt-table{width:100%;border-collapse:collapse;}' +
          '.ndt-table th{text-align:left;padding:6px 8px;color:var(--ndt-accent2);font-size:10px;text-transform:uppercase;}' +
          '.ndt-table td{padding:4px 8px;border-bottom:1px solid #21262d;font-size:11px;}' +
          '.ndt-metric-card{display:inline-block;background:var(--ndt-surface);border:1px solid var(--ndt-border);border-radius:8px;padding:12px;margin:4px;min-width:100px;}' +
          '.ndt-metric-value{font-size:20px;font-weight:bold;color:var(--ndt-accent2);}' +
          '.ndt-metric-label{font-size:10px;color:var(--ndt-text-dim);text-transform:uppercase;}';
        (document.head || document.documentElement).appendChild(style);
      }

      var consoleBadge = h('span', { className: 'ndt-badge', id: 'ndt-console-count', text: String(this.consoleLogs.length) });
      var networkBadge = h('span', { className: 'ndt-badge', id: 'ndt-network-count', text: String(this.networkLogs.length) });

      var header = h('div', { className: 'ndt-header' }, [
        h('div', { className: 'ndt-tab active', 'data-tab': 'elements', text: 'Elements' }),
        h('div', { className: 'ndt-tab', 'data-tab': 'console' }, ['Console ', consoleBadge]),
        h('div', { className: 'ndt-tab', 'data-tab': 'network' }, ['Network ', networkBadge]),
        h('div', { className: 'ndt-tab', 'data-tab': 'storage', text: 'Storage' }),
        h('div', { className: 'ndt-tab', 'data-tab': 'performance', text: 'Performance' }),
        h('div', { className: 'ndt-tab', 'data-tab': 'scraper', text: 'Scraper' }),
        h('div', { className: 'ndt-tab', 'data-tab': 'settings', text: 'Settings' }),
        h('div', { className: 'ndt-actions' }, [
          h('button', { className: 'ndt-btn', id: 'ndt-btn-min', text: '_' }),
          h('button', { className: 'ndt-btn', id: 'ndt-btn-close', text: 'X' })
        ])
      ]);

      var body = h('div', { className: 'ndt-body', id: 'ndt-body-content' });
      var consoleBar = h('div', { className: 'ndt-input-bar', id: 'ndt-console-bar', style: { display: 'none' } }, [
        h('span', { style: { color: 'var(--ndt-accent2)', padding: '8px 0 8px 8px' }, text: '>' }),
        h('input', { className: 'ndt-input', id: 'ndt-eval-input', placeholder: 'Execute JavaScript...' })
      ]);

      var container = h('div', { id: 'native-devtools-root' }, [header, body, consoleBar]);
      container.addEventListener('touchstart', function (e) { e.stopPropagation(); }, { passive: true });
      container.addEventListener('touchmove', function (e) { e.stopPropagation(); }, { passive: true });

      (document.body || document.documentElement).appendChild(container);
      this.renderElements();
    },

    bindEvents: function () {
      var self = this;
      document.querySelectorAll('.ndt-tab').forEach(function (tab) {
        tab.addEventListener('click', function (e) {
          var tabEl = e.target.closest('.ndt-tab');
          if (!tabEl) return;
          document.querySelectorAll('.ndt-tab').forEach(function (t) { t.classList.remove('active'); });
          tabEl.classList.add('active');
          self.activeTab = tabEl.getAttribute('data-tab');
          var consoleBar = document.getElementById('ndt-console-bar');
          if (consoleBar) consoleBar.style.display = self.activeTab === 'console' ? 'flex' : 'none';
          self.render();
        });
      });

      var closeBtn = document.getElementById('ndt-btn-close');
      if (closeBtn) {
        closeBtn.addEventListener('click', function () {
          var root = document.getElementById('native-devtools-root');
          if (root) root.remove();
          window.__NATIVE_DEVTOOLS_INSTALLED__ = false;
          notifyAndroid(false);
        });
      }

      var minBtn = document.getElementById('ndt-btn-min');
      if (minBtn) {
        minBtn.addEventListener('click', function () {
          var root = document.getElementById('native-devtools-root');
          if (!root) return;
          var minimized = root.style.height === '35px';
          root.style.height = minimized ? '55vh' : '35px';
          notifyAndroid(minimized);
        });
      }

      var evalInput = document.getElementById('ndt-eval-input');
      if (evalInput) {
        evalInput.addEventListener('keydown', function (e) {
          if (e.key === 'Enter') {
            var val = e.target.value;
            if (!val) return;
            self.consoleLogs.push({ type: 'info', time: new Date().toLocaleTimeString(), message: '> ' + val, count: 1 });
            try {
              var res = (0, eval)(val);
              self.consoleLogs.push({ type: 'log', time: new Date().toLocaleTimeString(), message: String(res), count: 1 });
            } catch (err) {
              self.consoleLogs.push({ type: 'error', time: new Date().toLocaleTimeString(), message: err.message, count: 1 });
            }
            e.target.value = '';
            self.renderConsole();
          }
        });
      }
    },

    render: function () {
      this.updateBadges();
      switch (this.activeTab) {
        case 'elements': this.renderElements(); break;
        case 'console': this.renderConsole(); break;
        case 'network': this.renderNetwork(); break;
        case 'storage': this.renderStorage(); break;
        case 'performance': this.renderPerformance(); break;
        case 'scraper': this.renderScraper(); break;
        case 'settings': this.renderSettings(); break;
      }
    },

    updateBadges: function () {
      var cb = document.getElementById('ndt-console-count');
      var nb = document.getElementById('ndt-network-count');
      if (cb) cb.textContent = String(this.consoleLogs.length);
      if (nb) nb.textContent = String(this.networkLogs.length);
    },

    renderElements: function () {
      var body = document.getElementById('ndt-body-content');
      if (!body) return;
      clearNode(body);
      var html = document.documentElement ? document.documentElement.outerHTML : '';
      var truncated = html.length > 12000 ? html.substring(0, 12000) + '\n... [truncated]' : html;
      var pre = h('pre', {
        style: {
          whiteSpace: 'pre-wrap',
          wordBreak: 'break-all',
          color: '#7ee787',
          maxHeight: '400px',
          overflow: 'auto',
          background: 'var(--ndt-surface)',
          padding: '12px',
          borderRadius: '8px',
          border: '1px solid var(--ndt-border)'
        },
        text: truncated
      });
      var search = h('input', {
        className: 'ndt-search',
        placeholder: 'Filter elements...',
        style: { marginBottom: '8px', width: '100%' },
        onInput: function (e) {
          var q = e.target.value.toLowerCase();
          if (!q) {
            pre.textContent = truncated;
            return;
          }
          var lines = truncated.split('\n').filter(function (line) {
            return line.toLowerCase().indexOf(q) !== -1;
          });
          pre.textContent = lines.join('\n') || 'No matching lines.';
        }
      });
      body.appendChild(h('div', null, [
        h('h4', { style: { color: 'var(--ndt-accent2)', margin: '0 0 8px 0' }, text: 'DOM Explorer' }),
        search,
        pre
      ]));
    },

    renderConsole: function () {
      var body = document.getElementById('ndt-body-content');
      if (!body) return;
      clearNode(body);
      var self = this;
      var ce = this.consoleLogs.length;
      var ceE = this.consoleLogs.filter(function (l) { return l.type === 'error'; }).length;
      var ceW = this.consoleLogs.filter(function (l) { return l.type === 'warn'; }).length;

      var entriesDiv = h('div', { id: 'ndt-centries' });
      if (ce === 0) {
        entriesDiv.appendChild(h('div', { style: { color: 'var(--ndt-text-dim)' }, text: 'Console is empty.' }));
      } else {
        this.consoleLogs.forEach(function (l) {
          var row = h('div', { className: 'ndt-log ' + l.type, 'data-type': l.type }, [
            h('span', { style: { color: 'var(--ndt-text-dim)' }, text: '[' + l.time + '] ' }),
            h('b', { text: l.type.toUpperCase() + ': ' }),
            l.message,
            l.count > 1 ? h('span', { className: 'ndt-badge', text: String(l.count) }) : null
          ]);
          entriesDiv.appendChild(row);
        });
      }

      function applyConsoleFilter(filterType) {
        entriesDiv.querySelectorAll('.ndt-log').forEach(function (log) {
          log.style.display = (filterType === 'all' || log.getAttribute('data-type') === filterType) ? '' : 'none';
        });
      }

      var filterBar = h('div', { className: 'ndt-filter-bar' }, [
        h('button', {
          className: 'ndt-filter-btn active',
          text: 'All (' + ce + ')',
          onClick: function (e) {
            filterBar.querySelectorAll('.ndt-filter-btn').forEach(function (b) { b.classList.remove('active'); });
            e.target.classList.add('active');
            applyConsoleFilter('all');
          }
        }),
        h('button', {
          className: 'ndt-filter-btn',
          text: 'Errors (' + ceE + ')',
          onClick: function (e) {
            filterBar.querySelectorAll('.ndt-filter-btn').forEach(function (b) { b.classList.remove('active'); });
            e.target.classList.add('active');
            applyConsoleFilter('error');
          }
        }),
        h('button', {
          className: 'ndt-filter-btn',
          text: 'Warnings (' + ceW + ')',
          onClick: function (e) {
            filterBar.querySelectorAll('.ndt-filter-btn').forEach(function (b) { b.classList.remove('active'); });
            e.target.classList.add('active');
            applyConsoleFilter('warn');
          }
        }),
        h('input', {
          className: 'ndt-search',
          placeholder: 'Search...',
          onInput: function (e) {
            var q = e.target.value.toLowerCase();
            entriesDiv.querySelectorAll('.ndt-log').forEach(function (log) {
              log.style.display = log.textContent.toLowerCase().indexOf(q) !== -1 ? '' : 'none';
            });
          }
        }),
        h('button', {
          className: 'ndt-btn',
          text: 'Clear',
          onClick: function () {
            self.consoleLogs.length = 0;
            self.updateBadges();
            self.renderConsole();
          }
        })
      ]);

      body.appendChild(filterBar);
      body.appendChild(entriesDiv);
      body.scrollTop = body.scrollHeight;
    },

    renderNetwork: function () {
      var body = document.getElementById('ndt-body-content');
      if (!body) return;
      clearNode(body);
      var self = this;

      var tbody = h('tbody', { id: 'ndt-ntbody' });
      this.networkLogs.forEach(function (n) {
        var ok = typeof n.status === 'number' && n.status >= 200 && n.status < 300;
        tbody.appendChild(h('tr', { 'data-nt': n.type }, [
          h('td', { style: { color: '#79c0ff', fontWeight: 'bold' }, text: n.method }),
          h('td', { style: { color: '#d2a8ff' }, text: n.type.toUpperCase() }),
          h('td', { style: { maxWidth: '200px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }, text: n.url }),
          h('td', { style: { color: ok ? '#56d364' : '#ff7b72', fontWeight: 'bold' }, text: String(n.status) }),
          h('td', { style: { color: 'var(--ndt-text-dim)' }, text: n.duration })
        ]));
      });

      function filterNet(nt) {
        tbody.querySelectorAll('tr').forEach(function (row) {
          row.style.display = (nt === 'all' || row.getAttribute('data-nt') === nt) ? '' : 'none';
        });
      }

      var filterBar = h('div', { className: 'ndt-filter-bar' }, [
        ['all', 'All'], ['xhr', 'XHR'], ['fetch', 'Fetch'], ['img', 'Img'], ['script', 'JS']
      ].map(function (pair, idx) {
        return h('button', {
          className: 'ndt-filter-btn' + (idx === 0 ? ' active' : ''),
          text: pair[1],
          onClick: function (e) {
            filterBar.querySelectorAll('.ndt-filter-btn').forEach(function (b) { b.classList.remove('active'); });
            e.target.classList.add('active');
            filterNet(pair[0]);
          }
        });
      }).concat([
        h('input', {
          className: 'ndt-search',
          placeholder: 'Filter URL...',
          onInput: function (e) {
            var q = e.target.value.toLowerCase();
            tbody.querySelectorAll('tr').forEach(function (row) {
              row.style.display = row.textContent.toLowerCase().indexOf(q) !== -1 ? '' : 'none';
            });
          }
        }),
        h('button', {
          className: 'ndt-btn',
          text: 'Clear',
          onClick: function () {
            self.networkLogs.length = 0;
            self.updateBadges();
            self.renderNetwork();
          }
        })
      ]));

      var table = h('table', { className: 'ndt-table' }, [
        h('thead', null, [
          h('tr', null, [
            h('th', { text: 'Method' }),
            h('th', { text: 'Type' }),
            h('th', { text: 'URL' }),
            h('th', { text: 'Status' }),
            h('th', { text: 'Duration' })
          ])
        ]),
        tbody
      ]);

      body.appendChild(filterBar);
      body.appendChild(table);
    },

    renderStorage: function () {
      var body = document.getElementById('ndt-body-content');
      if (!body) return;
      clearNode(body);
      var c = document.cookie || 'None';
      var l = 'N/A', s = 'N/A';
      try { l = JSON.stringify(localStorage, null, 2); } catch (e) {}
      try { s = JSON.stringify(sessionStorage, null, 2); } catch (e) {}

      body.appendChild(h('h4', { style: { color: 'var(--ndt-accent2)' }, text: 'Cookies' }));
      body.appendChild(h('div', { className: 'ndt-log', style: { background: 'var(--ndt-surface)', padding: '8px', borderRadius: '6px' }, text: c }));
      body.appendChild(h('h4', { style: { color: 'var(--ndt-accent2)', marginTop: '16px' }, text: 'Local Storage' }));
      body.appendChild(h('pre', { className: 'ndt-log', style: { background: 'var(--ndt-surface)', padding: '8px', borderRadius: '6px', maxHeight: '150px', overflow: 'auto' }, text: l }));
      body.appendChild(h('h4', { style: { color: 'var(--ndt-accent2)', marginTop: '16px' }, text: 'Session Storage' }));
      body.appendChild(h('pre', { className: 'ndt-log', style: { background: 'var(--ndt-surface)', padding: '8px', borderRadius: '6px', maxHeight: '150px', overflow: 'auto' }, text: s }));
    },

    renderPerformance: function () {
      var body = document.getElementById('ndt-body-content');
      if (!body) return;
      clearNode(body);
      var nav = performance.getEntriesByType('navigation')[0];
      var paint = performance.getEntriesByType('paint');
      var fcp = paint.find(function (e) { return e.name === 'first-contentful-paint'; });
      var fp = paint.find(function (e) { return e.name === 'first-paint'; });

      function card(val, label) {
        return h('div', { className: 'ndt-metric-card' }, [
          h('div', { className: 'ndt-metric-value', text: String(val) }),
          h('div', { className: 'ndt-metric-label', text: label })
        ]);
      }

      body.appendChild(h('h4', { style: { color: 'var(--ndt-accent2)', marginTop: '0' }, text: 'Performance' }));
      body.appendChild(h('div', { style: { display: 'flex', flexWrap: 'wrap', gap: '8px', marginBottom: '16px' } }, [
        card((fp ? Math.round(fp.startTime) : '—') + 'ms', 'First Paint'),
        card((fcp ? Math.round(fcp.startTime) : '—') + 'ms', 'FCP'),
        card((nav ? Math.round(nav.domContentLoadedEventEnd) : '—') + 'ms', 'DOM Loaded'),
        card(performance.getEntriesByType('resource').length, 'Resources'),
        card(document.querySelectorAll('*').length, 'DOM Nodes')
      ]));
    },

    renderScraper: function () {
      var body = document.getElementById('ndt-body-content');
      if (!body) return;
      clearNode(body);
      var links = Array.from(document.querySelectorAll('a[href]')).map(function (a) { return a.href; });
      var imgs = Array.from(document.querySelectorAll('img')).map(function (i) { return i.src; });

      var resBox = h('div', { id: 'ndt-sres', style: { marginTop: '8px' } });
      var selInput = h('input', { className: 'ndt-search', id: 'ndt-ssel', placeholder: 'CSS Selector', style: { width: '100%' } });

      body.appendChild(h('h4', { style: { color: 'var(--ndt-accent2)' }, text: 'Scraper Overview' }));
      body.appendChild(h('div', { style: { display: 'flex', flexWrap: 'wrap', gap: '8px', marginBottom: '12px' } }, [
        h('div', { className: 'ndt-metric-card' }, [
          h('div', { className: 'ndt-metric-value', text: String(links.length) }),
          h('div', { className: 'ndt-metric-label', text: 'Links' })
        ]),
        h('div', { className: 'ndt-metric-card' }, [
          h('div', { className: 'ndt-metric-value', text: String(imgs.length) }),
          h('div', { className: 'ndt-metric-label', text: 'Images' })
        ])
      ]));

      body.appendChild(h('h4', { style: { color: 'var(--ndt-accent2)' }, text: 'Links' }));
      body.appendChild(h('div', { style: { maxHeight: '120px', overflow: 'auto', background: 'var(--ndt-surface)', padding: '8px', borderRadius: '6px' } },
        links.slice(0, 15).map(function (l) {
          return h('div', { style: { padding: '2px 0', fontSize: '11px' }, text: l });
        })
      ));

      body.appendChild(h('div', { style: { marginTop: '12px' } }, [
        selInput,
        h('button', {
          className: 'ndt-btn',
          style: { marginTop: '4px' },
          text: 'Run Query',
          onClick: function () {
            clearNode(resBox);
            var s = selInput.value.trim();
            if (!s) return;
            try {
              var els = document.querySelectorAll(s);
              var results = Array.from(els).slice(0, 50).map(function (el) {
                return { tag: el.tagName.toLowerCase(), text: el.textContent ? el.textContent.trim().substring(0, 100) : '' };
              });
              resBox.appendChild(h('pre', {
                style: { background: 'var(--ndt-surface)', padding: '8px', borderRadius: '6px', maxHeight: '200px', overflow: 'auto' },
                text: JSON.stringify(results, null, 2)
              }));
            } catch (err) {
              resBox.appendChild(h('div', { className: 'ndt-log error', text: 'Error: ' + err.message }));
            }
          }
        }),
        resBox
      ]));
    },

    renderSettings: function () {
      var body = document.getElementById('ndt-body-content');
      if (!body) return;
      clearNode(body);
      var self = this;

      var themeSelect = h('select', {
        style: { background: 'var(--ndt-surface)', color: 'var(--ndt-text)', border: '1px solid var(--ndt-border)', padding: '4px 8px', borderRadius: '4px' },
        onChange: function (e) {
          self.config.theme = e.target.value;
          var root = document.getElementById('native-devtools-root');
          if (!root) return;
          if (self.config.theme === 'light') {
            root.style.setProperty('--ndt-bg', '#fff');
            root.style.setProperty('--ndt-surface', '#f6f8fa');
            root.style.setProperty('--ndt-border', '#d0d7de');
            root.style.setProperty('--ndt-text', '#1f2328');
            root.style.setProperty('--ndt-text-dim', '#656d76');
          } else {
            root.style.setProperty('--ndt-bg', '#0d1117');
            root.style.setProperty('--ndt-surface', '#161b22');
            root.style.setProperty('--ndt-border', '#30363d');
            root.style.setProperty('--ndt-text', '#c9d1d9');
            root.style.setProperty('--ndt-text-dim', '#8b949e');
          }
        }
      }, [
        h('option', { value: 'dark', text: 'Dark' }),
        h('option', { value: 'light', text: 'Light' })
      ]);
      themeSelect.value = this.config.theme;

      var fontValueSpan = h('span', { text: ' ' + this.config.fontSize + 'px' });
      var fontInput = h('input', {
        type: 'range',
        min: '10',
        max: '16',
        value: String(this.config.fontSize),
        onInput: function (e) {
          self.config.fontSize = parseInt(e.target.value, 10);
          fontValueSpan.textContent = ' ' + self.config.fontSize + 'px';
          var root = document.getElementById('native-devtools-root');
          if (root) root.style.fontSize = self.config.fontSize + 'px';
        }
      });

      body.appendChild(h('h4', { style: { color: 'var(--ndt-accent2)', marginTop: '0' }, text: 'Settings' }));
      body.appendChild(h('table', { className: 'ndt-table' }, [
        h('tr', null, [
          h('td', { style: { fontWeight: 'bold', width: '160px' }, text: 'Theme' }),
          h('td', null, [themeSelect])
        ]),
        h('tr', null, [
          h('td', { style: { fontWeight: 'bold' }, text: 'Font Size' }),
          h('td', null, [fontInput, fontValueSpan])
        ])
      ]));
      body.appendChild(h('div', { style: { marginTop: '16px' } }, [
        h('button', {
          className: 'ndt-btn',
          text: 'Reset Settings',
          onClick: function () {
            self.config = { theme: 'dark', fontSize: 12, maxConsoleEntries: 500, showTimestamps: true, networkFilter: 'all' };
            self.renderSettings();
          }
        })
      ]));
    }
  };

  DevTools.init();
})();
