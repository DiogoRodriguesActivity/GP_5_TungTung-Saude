import { requisicaoApi, configurarFormularioApi, conectarAcoesTabela, configurarBuscaTabela } from '../api.js';
import { criarLinhaProfissional } from '../componentes/linha-profissional.js';

const recurso = 'profissionais';
const painel = document.querySelector('[data-type="lista-profissionais"]');
const form = document.querySelector('form[aria-label="Formulário de profissional"]');
let profissionais = [];
configurarBuscaTabela(painel);

const formulario = configurarFormularioApi(form, recurso, {
    name: { api: 'nome' },
    registry: { api: 'crm' },
    specialty: { api: 'especialidade' },
    phone: { api: 'telefone' },
    email: { api: 'email' }
}, carregar);

function renderizar() {
    painel.querySelector('.app-table-wrap')?.remove();
    const empty = painel.querySelector('.app-empty');
    if (empty) empty.hidden = profissionais.length > 0;
    if (profissionais.length === 0) return;

    const wrap = document.createElement('div');
    wrap.className = 'app-table-wrap';
    const tabela = document.createElement('table');
    tabela.className = 'app-table';
    tabela.innerHTML = `
        <thead><tr><th>Profissional</th><th>Especialidade</th><th>CRM</th><th class="app-table__actions">Ações</th></tr></thead>
        <tbody></tbody>`;
    const tbody = tabela.querySelector('tbody');
    profissionais.forEach(profissional => {
        const linha = criarLinhaProfissional(profissional);
        linha.dataset.id = profissional.id;
        tbody.appendChild(linha);
    });
    wrap.appendChild(tabela);
    painel.appendChild(wrap);
    painel.querySelector('.app-record-count').textContent = `${profissionais.length} registro(s)`;
}

async function carregar() {
    profissionais = await requisicaoApi(recurso);
    renderizar();
}

conectarAcoesTabela(painel, recurso, formulario, () => profissionais, carregar);
carregar().catch(erro => {
    painel.querySelector('.app-empty').hidden = false;
    painel.querySelector('.app-empty strong').textContent = 'Não foi possível carregar os profissionais';
    painel.querySelector('.app-record-count').textContent = 'Falha ao consultar a API';
    painel.prepend(Object.assign(document.createElement('p'), {
        className: 'app-api-message',
        textContent: erro.message
    }));
});
