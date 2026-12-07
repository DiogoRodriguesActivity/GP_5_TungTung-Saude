import { requisicaoApi, configurarFormularioApi, conectarAcoesTabela, configurarBuscaTabela, formatarDataFormulario } from '../api.js';
import { criarLinhaPaciente } from '../componentes/linha-paciente.js';

const recurso = 'pacientes';
const painel = document.querySelector('[data-type="lista-pacientes"]');
const form = document.querySelector('form[aria-label="Formulário de paciente"]');
let pacientes = [];
configurarBuscaTabela(painel);

const formulario = configurarFormularioApi(form, recurso, {
    name: { api: 'nome' },
    cpf: { api: 'cpf' },
    birthDate: { api: 'dataNascimento', paraFormulario: formatarDataFormulario },
    phone: { api: 'telefone' },
    email: { api: 'email' },
    address: { api: 'endereco' },
    companion: { api: 'acompanhante' }
}, carregar);

function renderizar() {
    painel.querySelector('.app-table-wrap')?.remove();
    const empty = painel.querySelector('.app-empty');
    if (empty) empty.hidden = pacientes.length > 0;
    if (pacientes.length === 0) return;

    const wrap = document.createElement('div');
    wrap.className = 'app-table-wrap';
    const tabela = document.createElement('table');
    tabela.className = 'app-table';
    tabela.innerHTML = `
        <thead><tr><th>Paciente</th><th>CPF</th><th>Idade</th><th class="app-table__actions">Ações</th></tr></thead>
        <tbody></tbody>`;
    const tbody = tabela.querySelector('tbody');
    pacientes.forEach(paciente => {
        const linha = criarLinhaPaciente(paciente);
        linha.dataset.id = paciente.id;
        tbody.appendChild(linha);
    });
    wrap.appendChild(tabela);
    painel.appendChild(wrap);
    painel.querySelector('.app-record-count').textContent = `${pacientes.length} registro(s)`;
}

async function carregar() {
    pacientes = await requisicaoApi(recurso);
    renderizar();
}

conectarAcoesTabela(painel, recurso, formulario, () => pacientes, carregar);
carregar().catch(erro => {
    painel.querySelector('.app-empty').hidden = false;
    painel.querySelector('.app-empty strong').textContent = 'Não foi possível carregar os pacientes';
    painel.querySelector('.app-record-count').textContent = 'Falha ao consultar a API';
    painel.prepend(Object.assign(document.createElement('p'), {
        className: 'app-api-message',
        textContent: erro.message
    }));
});
