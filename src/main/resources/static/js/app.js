// Utilitários simples para comunicação entre as telas da Sprint 1 e a API REST da Sprint 2
async function apiFetch(url, options = {}) {
  const config = {
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options
  };
  const response = await fetch(url, config);
  if (response.status === 204) return null;
  const data = await response.json().catch(() => null);
  if (!response.ok) {
    throw new Error((data && data.erro) ? data.erro : 'Erro ao processar requisição.');
  }
  return data;
}

function mostrarFeedback(elementoId, mensagem, erro = false) {
  const el = document.getElementById(elementoId);
  if (!el) return;
  el.textContent = mensagem;
  el.className = 'feedback ' + (erro ? 'erro' : 'ok');
}

function formatarData(dataIso) {
  if (!dataIso) return '—';
  const partes = dataIso.split('T')[0].split('-');
  if (partes.length !== 3) return dataIso;
  return `${partes[2]}/${partes[1]}/${partes[0]}`;
}
