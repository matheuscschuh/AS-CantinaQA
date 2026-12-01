const el = (id) => document.getElementById(id);
const dinheiro = (valor) => valor.toFixed(2).replace('.', ',');
let produtos = [];

function estoqueAtual() {
  const produto = produtos.find((p) => p.id === Number(el('produto').value));
  el('estoque').textContent = produto ? produto.estoque : '—';
}
async function carregarProdutos() {
  const selecionado = el('produto').value;
  const resposta = await fetch('/api/produtos');
  if (!resposta.ok) throw new Error('Não foi possível carregar o catálogo.');
  produtos = await resposta.json();
  el('produto').replaceChildren(...produtos.map((p) => {
    const option = document.createElement('option');
    option.value = p.id;
    option.textContent = `${p.nome} — R$ ${dinheiro(p.preco)}`;
    return option;
  }));
  if (produtos.some((p) => String(p.id) === selecionado)) el('produto').value = selecionado;
  el('produto').disabled = false;
  el('btn-pedir').disabled = false;
  estoqueAtual();
}
el('produto').addEventListener('change', estoqueAtual);
el('form-pedido').addEventListener('submit', async (evento) => {
  evento.preventDefault();
  el('erro').hidden = true;
  el('resultado').hidden = true;
  el('btn-pedir').disabled = true;
  try {
    const resposta = await fetch('/api/pedidos', {
      method: 'POST', headers: {'Content-Type': 'application/json'},
      body: JSON.stringify({produtoId: Number(el('produto').value), quantidade: Number(el('quantidade').value)})
    });
    const dados = await resposta.json();
    if (!resposta.ok) throw new Error(dados.mensagem);
    el('pedido-id').textContent = String(dados.id);
    for (const campo of ['subtotal', 'desconto', 'total']) el(campo).textContent = dinheiro(dados[campo]);
    el('vazio').hidden = true;
    el('resultado').hidden = false;
    await carregarProdutos();
  } catch (erro) {
    el('erro').textContent = erro.message;
    el('erro').hidden = false;
  } finally { el('btn-pedir').disabled = false; }
});
carregarProdutos().catch((erro) => { el('erro').textContent = erro.message; el('erro').hidden = false; });
