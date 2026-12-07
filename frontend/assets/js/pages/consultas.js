import { requisicaoApi, configurarFormularioApi, conectarAcoesTabela, configurarBuscaTabela, preencherSelect, formatarDataFormulario } from '../api.js';

const recurso = 'consultas';
const painel = document.querySelector('[data-type="lista-consultas"]');
const form = document.querySelector('form[aria-label="Formulário de consulta"]');
let consultas = [];
let pacientes = [];
let profissionais = [];
configurarBuscaTabela(painel);

const formulario = configurarFormularioApi(form, recurso, {
    patient: { api: 'pacienteId' },
    professional: { api: 'profissionalId' },
    date: { api: 'data', paraFormulario: formatarDataFormulario },
    time: { api: 'horario' },
    reason: { api: 'motivo' },
    notes: { api: 'observacaoMedica' },
    status: { api: 'status' }
}, carregar);

function renderizar() {
    painel.querySelector('.app-table-wrap')?.remove();
    const empty = painel.querySelector('.app-empty');
    if (empty) empty.hidden = consultas.length > 0;
    if (consultas.length === 0) return;

    const wrap = document.createElement('div');
    wrap.className = 'app-table-wrap';
    const tabela = document.createElement('table');
    tabela.className = 'app-table';
    tabela.innerHTML = `
        <thead><tr><th>Paciente</th><th>Profissional</th><th>Data</th><th>Motivo</th><th>Situação</th><th class="app-table__actions">Ações</th></tr></thead>
        <tbody></tbody>`;
    const tbody = tabela.querySelector('tbody');
    consultas.forEach(consulta => {
        const linha = document.createElement('tr');
        linha.dataset.id = consulta.id;
        const paciente = pacientes.find(item => item.id === consulta.pacienteId);
        const profissional = profissionais.find(item => item.id === consulta.profissionalId);
        for (const texto of [
            paciente?.nome ?? '-',
            profissional?.nome ?? '-',
            consulta.data ?? '-',
            consulta.motivo ?? '-',
            consulta.status ?? '-'
        ]) {
            const celula = document.createElement('td');
            celula.textContent = texto;
            linha.appendChild(celula);
        }
        const acoes = document.createElement('td');
        acoes.className = 'app-table__actions';
        acoes.appendChild(criarBotao('Editar', 'editar'));
        acoes.appendChild(criarBotao('Excluir', 'excluir'));
        linha.appendChild(acoes);
        tbody.appendChild(linha);
    });
    wrap.appendChild(tabela);
    painel.appendChild(wrap);
    painel.querySelector('.app-record-count').textContent = `${consultas.length} registro(s)`;
}

function criarBotao(texto, acao) {
    const botao = document.createElement('button');
    botao.type = 'button';
    botao.textContent = texto;
    botao.dataset.action = acao;
    if (acao === 'excluir') botao.className = 'app-table__delete';
    return botao;
}

async function carregar() {
    [consultas, pacientes, profissionais] = await Promise.all([
        requisicaoApi(recurso),
        requisicaoApi('pacientes'),
        requisicaoApi('profissionais')
    ]);
    preencherSelect(form.elements.patient, pacientes, 'Selecione um paciente', item => item.nome);
    preencherSelect(form.elements.professional, profissionais, 'Selecione um profissional', item => item.nome);
    renderizar();
}

conectarAcoesTabela(painel, recurso, formulario, () => consultas, carregar);
carregar().catch(erro => {
    painel.querySelector('.app-empty').hidden = false;
    painel.querySelector('.app-empty strong').textContent = 'Não foi possível carregar as consultas';
    painel.querySelector('.app-record-count').textContent = 'Falha ao consultar a API';
    painel.prepend(Object.assign(document.createElement('p'), {
        className: 'app-api-message',
        textContent: erro.message
    }));
});
