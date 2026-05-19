const ALLOWED_FORM_METHODS = new Set(['get', 'post']);

export function buildSafeAlipayForm(formHtml: string, documentRef: Document = document): HTMLFormElement {
  const parser = new DOMParser();
  const parsed = parser.parseFromString(formHtml, 'text/html');
  const forms = Array.from(parsed.body.querySelectorAll('form'));

  if (forms.length !== 1) {
    throw new Error('支付宝返回内容中必须包含且只能包含一个支付表单');
  }

  const sourceForm = forms[0];
  if (sourceForm.querySelector('script, iframe, object, embed')) {
    throw new Error('支付宝支付表单包含不允许的节点');
  }

  const action = sourceForm.getAttribute('action');
  if (!action || !/^https?:\/\//i.test(action)) {
    throw new Error('支付宝支付表单缺少合法提交地址');
  }

  const method = (sourceForm.getAttribute('method') ?? 'post').toLowerCase();
  if (!ALLOWED_FORM_METHODS.has(method)) {
    throw new Error('支付宝支付表单提交方式不受支持');
  }

  const safeForm = documentRef.createElement('form');
  safeForm.action = action;
  safeForm.method = method;
  safeForm.style.display = 'none';

  const target = sourceForm.getAttribute('target');
  if (target && ['_self', '_blank', '_parent', '_top'].includes(target)) {
    safeForm.target = target;
  }

  sourceForm.querySelectorAll('input').forEach((input) => {
    const type = (input.getAttribute('type') ?? 'hidden').toLowerCase();
    const name = input.getAttribute('name');
    if (type !== 'hidden' || !name) {
      throw new Error('支付宝支付表单只允许 hidden input 字段');
    }

    const safeInput = documentRef.createElement('input');
    safeInput.type = 'hidden';
    safeInput.name = name;
    safeInput.value = input.getAttribute('value') ?? '';
    safeForm.appendChild(safeInput);
  });

  return safeForm;
}

export function submitAlipayForm(formHtml: string) {
  if (formHtml.startsWith('http://') || formHtml.startsWith('https://')) {
    window.location.assign(formHtml);
    return;
  }

  const form = buildSafeAlipayForm(formHtml);
  document.body.appendChild(form);
  form.submit();
}
