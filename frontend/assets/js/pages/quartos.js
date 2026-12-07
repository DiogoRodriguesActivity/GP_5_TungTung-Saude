import { requisicaoApi, configurarFormularioApi, conectarAcoesTabela, configurarBuscaTabela } from '../api.js';
import { criarLinhaQuarto } from '../componentes/linha-quarto.js';

const recurso = 'quartos';
const painel = document.querySelector('[data-type="lista-quartos"]');
const form = document.querySelector('form[aria-label="Formulário de quarto"]');
let quartos = [];
configurarBuscaTabela(painel);

const formulario = configurarFormularioApi(form, recurso, {
    number: { api: 'numeroIdentificacao' },
    floor: { api: 'andar' },
    capacity: { api: 'capacidadeMaxima' }
}, carregar, {
    dadosExtras: (_form, quarto) => ({ capacidadeAtual: quarto?.capacidadeAtual ?? 0 })
});

function renderizar() {
    painel.querySelector('.app-table-wrap')?.remove();
    const empty = painel.querySelector('.app-empty');
    if (empty) empty.hidden = quartos.length > 0;
    if (quartos.length === 0) return;

    const wrap = document.createElement('div');
    wrap.className = 'app-table-wrap';
    const tabela = document.createElement('table');
    tabela.className = 'app-table';
    tabela.innerHTML = `
        <thead><tr><th>Número</th><th>Andar</th><th>Capacidade</th><th>Situação</th><th class="app-table__actions">Ações</th></tr></thead>
        <tbody></tbody>`;
    const tbody = tabela.querySelector('tbody');
    quartos.forEach(quarto => {
        const linha = criarLinhaQuarto(quarto);
        linha.dataset.id = quarto.id;
        tbody.appendChild(linha);
    });
    wrap.appendChild(tabela);
    painel.appendChild(wrap);
    painel.querySelector('.app-record-count').textContent = `${quartos.length} registro(s)`;
}

async function carregar() {
    quartos = await requisicaoApi(recurso);
    renderizar();
}

conectarAcoesTabela(painel, recurso, formulario, () => quartos, carregar);
carregar().catch(erro => {
    painel.querySelector('.app-empty').hidden = false;
    painel.querySelector('.app-empty strong').textContent = 'Não foi possível carregar os quartos';
    painel.querySelector('.app-record-count').textContent = 'Falha ao consultar a API';
    painel.prepend(Object.assign(document.createElement('p'), {
        className: 'app-api-message',
        textContent: erro.message
    }));
});
