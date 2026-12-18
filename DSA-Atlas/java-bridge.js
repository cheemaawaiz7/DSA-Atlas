/* The browser handles controls and drawing. Java owns the algorithm operations. */
(() => {
  async function callJava(route, parameters) {
    const query = new URLSearchParams(parameters);
    const response = await fetch(`/api/${route}?${query}`);
    const data = await response.json();
    if (!response.ok || data.error) throw new Error(data.error || 'Java server request failed.');
    return data;
  }

  function showTrace(logId, traceId, message, step = 'JAVA') {
    const log = document.getElementById(logId);
    const trace = document.getElementById(traceId);
    if (log) log.textContent = message;
    if (trace) trace.textContent = step;
  }

  function showError(error, logId, traceId) {
    showTrace(logId, traceId, error.message || 'Could not reach the Java server.', 'ERROR');
  }

  async function runSearchAndSort() {
    const algorithm = document.getElementById('algo').value;
    const values = document.getElementById('array-input').value.replaceAll(' ', '');
    const parameters = {algorithm, values};
    if (algorithm.includes('Search')) {
      const target = document.getElementById('target').value;
      if (target === '') { toast('Enter a target number'); return; }
      parameters.target = target;
    }
    try {
      const data = await callJava('algorithm', parameters);
      if (algorithm.includes('Sort')) {
        clearInterval(timer);
        const steps = data.steps || [];
        let index = 0;
        const advance = () => {
          if (index >= steps.length) {
            clearInterval(timer);
            state.values = data.values;
            return;
          }
          const current = steps[index++];
          state.values = current.arr;
          paintBars(current.active || [], current.done || []);
          showTrace(
            'trace-log',
            'trace-index',
            `${String(index).padStart(2, '0')}. ${current.msg}`,
            `${index} / ${steps.length}`
          );
          if (index >= steps.length) clearInterval(timer);
        };
        advance();
        if (steps.length > 1) timer = setInterval(advance, 600);
      } else {
        state.values = data.values;
        paintBars(data.index >= 0 ? [data.index] : []);
        showTrace('trace-log', 'trace-index', data.message, 'JAVA RESULT');
      }
    } catch (error) { showError(error, 'trace-log', 'trace-index'); }
  }

  async function runTreeOperation(operation) {
    const structure = document.getElementById('structure').value;
    const input = document.getElementById('tree-value').value;
    if (operation !== 'traverse' && input === '') { toast('Enter a value first'); return; }
    const parameters = {
      kind: structure,
      operation,
      values: state.tree.join(','),
      value: input || '0'
    };
    try {
      const data = await callJava('tree', parameters);
      state.tree = data.values;
      renderTree();
      if (operation !== 'traverse') document.getElementById('tree-value').value = '';
      showTrace('tree-log', 'tree-trace-index', data.message + (operation === 'traverse' ? ` ${data.traversal.join(' → ')}` : ''), operation.toUpperCase());
    } catch (error) { showError(error, 'tree-log', 'tree-trace-index'); }
  }

  async function runGraphTraversal() {
    const traversal = document.getElementById('traversal').value.startsWith('BFS') ? 'BFS' : 'DFS';
    const start = document.getElementById('start-node').value;
    try {
      const data = await callJava('graph', {traversal, start});
      let index = 0;
      clearInterval(timer);
      const advance = () => {
        if (index >= data.order.length) { clearInterval(timer); return; }
        const vertex = data.order[index++];
        renderGraph(data.order.slice(0, index));
        showTrace('graph-log', 'graph-trace-index', `Java ${traversal}: visit ${vertex}. Order so far: ${data.order.slice(0, index).join(' → ')}`, `${index} / ${data.order.length}`);
      };
      advance();
      timer = setInterval(advance, 650);
      if (document.getElementById('graph-tab')) renderGraphTab();
    } catch (error) { showError(error, 'graph-log', 'graph-trace-index'); }
  }

  async function runHashOperation(operation) {
    const key = document.getElementById('hash-key').value;
    if (key === '') { toast('Enter a numeric key'); return; }
    const strategy = document.getElementById('hash-mode').value;
    const values = state.hash.flat().join(',');
    try {
      const data = await callJava('hash', {strategy, operation, values, key, capacity: '7'});
      if (data.buckets) state.hash = data.buckets;
      else state.hash = data.slots.map(slot => /^-?\d+$/.test(slot) ? [Number(slot)] : []);
      renderHash();
      if (operation !== 'search') document.getElementById('hash-key').value = '';
      let message;
      if (operation === 'insert') message = data.result ? `Java inserted ${key} at hash index ${data.hash}.` : `Key ${key} is already present or the table is full.`;
      else if (operation === 'search') message = data.result ? `Java found ${key} in the table (home index ${data.hash}).` : `Java did not find ${key}.`;
      else message = data.result ? `Java deleted ${key} from the table.` : `Key ${key} was not found.`;
      showTrace('hash-log', 'hash-trace-index', message, operation.toUpperCase());
    } catch (error) { showError(error, 'hash-log', 'hash-trace-index'); }
  }

  document.addEventListener('click', event => {
    const button = event.target.closest('button');
    if (!button) return;
    let action = null;
    if (button.id === 'run') action = runSearchAndSort;
    else if (button.id === 'insert-tree') action = () => runTreeOperation('insert');
    else if (button.id === 'delete-tree') action = () => runTreeOperation('delete');
    else if (button.id === 'traverse') action = () => runTreeOperation('traverse');
    else if (button.id === 'run-graph') action = runGraphTraversal;
    else if (button.id === 'hash-insert') action = () => runHashOperation('insert');
    else if (button.id === 'hash-search') action = () => runHashOperation('search');
    else if (button.id === 'hash-delete') action = () => runHashOperation('delete');
    if (!action) return;
    event.preventDefault();
    event.stopImmediatePropagation();
    action();
  }, true);
})();
