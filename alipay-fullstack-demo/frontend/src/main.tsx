import React from 'react';
import ReactDOM from 'react-dom/client';
import './styles.css';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';

type PayResponse = {
  formHtml: string;
};

type QueryResponse = {
  outTradeNo: string;
  tradeNo?: string;
  tradeStatus?: string;
  totalAmount?: string;
  rawBody?: string;
};

function generateTradeNo() {
  const timestamp = new Date().toISOString().replace(/\D/g, '').slice(0, 14);
  const suffix = Math.random().toString(36).slice(2, 8).toUpperCase();
  return `DEMO${timestamp}${suffix}`;
}

function getReturnParams() {
  return Object.fromEntries(new URLSearchParams(window.location.search).entries());
}

function submitAlipayForm(formHtml: string) {
  if (formHtml.startsWith('http://') || formHtml.startsWith('https://')) {
    window.location.assign(formHtml);
    return;
  }

  const container = document.createElement('div');
  container.innerHTML = formHtml;
  container.style.display = 'none';
  document.body.appendChild(container);

  const form = container.querySelector('form');
  if (!form) {
    document.body.removeChild(container);
    throw new Error('支付宝返回内容中没有可提交的支付表单');
  }
  form.submit();
}

function App() {
  const isResultPage = window.location.pathname === '/payment-result';
  const [outTradeNo, setOutTradeNo] = React.useState(generateTradeNo);
  const [subject, setSubject] = React.useState('支付宝电脑网站支付测试订单');
  const [totalAmount, setTotalAmount] = React.useState('0.01');
  const [queryNo, setQueryNo] = React.useState(outTradeNo);
  const [queryResult, setQueryResult] = React.useState<QueryResponse | null>(null);
  const [message, setMessage] = React.useState('');
  const [loading, setLoading] = React.useState(false);

  async function handlePay(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setMessage('');
    setLoading(true);

    try {
      const response = await fetch(`${API_BASE_URL}/api/alipay/pay`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ outTradeNo, subject, totalAmount }),
      });

      const body = await response.json();
      if (!response.ok) {
        throw new Error(body.message ?? '创建支付失败');
      }

      submitAlipayForm((body as PayResponse).formHtml);
    } catch (error) {
      setMessage(error instanceof Error ? error.message : '创建支付失败');
      setLoading(false);
    }
  }

  async function handleQuery() {
    setMessage('');
    setQueryResult(null);
    if (!queryNo.trim()) {
      setMessage('请输入商户订单号');
      return;
    }

    try {
      const response = await fetch(`${API_BASE_URL}/api/alipay/query/${encodeURIComponent(queryNo.trim())}`);
      const body = await response.json();
      if (!response.ok) {
        throw new Error(body.message ?? '查询失败');
      }
      setQueryResult(body as QueryResponse);
    } catch (error) {
      setMessage(error instanceof Error ? error.message : '查询失败');
    }
  }

  if (isResultPage) {
    const params = getReturnParams();
    const returnedTradeNo = params.out_trade_no ?? '';

    return (
      <main className="app-shell">
        <section className="result-panel">
          <div>
            <p className="eyebrow">同步回跳</p>
            <h1>支付结果参数</h1>
            <p className="muted">这里展示的是支付宝同步回跳参数，最终状态请以异步通知或订单查询为准。</p>
          </div>
          <dl className="params-list">
            {Object.entries(params).map(([key, value]) => (
              <React.Fragment key={key}>
                <dt>{key}</dt>
                <dd>{value}</dd>
              </React.Fragment>
            ))}
          </dl>
          <div className="actions">
            <button type="button" onClick={() => {
              setQueryNo(returnedTradeNo);
              window.history.pushState({}, '', '/');
            }}>
              返回测试页
            </button>
          </div>
        </section>
      </main>
    );
  }

  return (
    <main className="app-shell">
      <section className="hero">
        <p className="eyebrow">Alipay Sandbox</p>
        <h1>支付宝电脑网站支付 Demo</h1>
        <p>React 前端调用 Spring Boot 后端创建支付表单，并跳转到支付宝沙箱收银台。</p>
      </section>

      <section className="workspace">
        <form className="panel" onSubmit={handlePay}>
          <h2>创建支付</h2>
          <label>
            商户订单号
            <div className="inline-field">
              <input value={outTradeNo} onChange={(event) => {
                setOutTradeNo(event.target.value);
                setQueryNo(event.target.value);
              }} required minLength={6} />
              <button type="button" className="secondary" onClick={() => {
                const nextTradeNo = generateTradeNo();
                setOutTradeNo(nextTradeNo);
                setQueryNo(nextTradeNo);
              }}>
                生成
              </button>
            </div>
          </label>
          <label>
            订单标题
            <input value={subject} onChange={(event) => setSubject(event.target.value)} required />
          </label>
          <label>
            金额
            <input
              type="number"
              min="0.01"
              step="0.01"
              value={totalAmount}
              onChange={(event) => setTotalAmount(event.target.value)}
              required
            />
          </label>
          <button type="submit" disabled={loading}>{loading ? '创建中...' : '去支付'}</button>
        </form>

        <section className="panel">
          <h2>订单查询</h2>
          <label>
            商户订单号
            <input value={queryNo} onChange={(event) => setQueryNo(event.target.value)} />
          </label>
          <button type="button" onClick={handleQuery}>查询状态</button>

          {queryResult && (
            <dl className="params-list compact">
              <dt>outTradeNo</dt>
              <dd>{queryResult.outTradeNo}</dd>
              <dt>tradeNo</dt>
              <dd>{queryResult.tradeNo ?? '-'}</dd>
              <dt>tradeStatus</dt>
              <dd>{queryResult.tradeStatus ?? '-'}</dd>
              <dt>totalAmount</dt>
              <dd>{queryResult.totalAmount ?? '-'}</dd>
            </dl>
          )}
        </section>
      </section>

      {message && <p className="toast">{message}</p>}
    </main>
  );
}

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>,
);
