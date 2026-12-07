import { requisicaoApi, configurarFormularioApi, conectarAcoesTabela, configurarBuscaTabela, preencherSelect, formatarDataFormulario } from '../api.js';
import { criarLinhaInternacao } from '../componentes/linha-internacao.js';

const recurso = 'internacoes';
const painel = document.querySelector('[data-type="lista-internacoes"]');
const form = document.querySelector('form[aria-label="Formulário de internação"]');
let internacoes = [];
let pacientes = [];
let profissionais = [];
let quartos = [];
configurarBuscaTabela(painel);

const formulario = configurarFormularioApi(form, recurso, {
    patient: { api: 'pacienteId' },
    professional: { api: 'profissionalId' },
    room: { api: 'quartoId' },
    companion: { api: 'acompanhante' },
    entryDate: { api: 'dataEntrada', paraFormulario: formatarDataFormulario },
    entryTime: { api: 'horarioEntrada' },
    exitTime: { api: 'horarioSaida' },
    expectedDischarge: { api: 'dataPrevistaAlta', paraFormulario: formatarDataFormulario },
    dischargeDate: { api: 'dataEfetivaAlta', paraFormulario: formatarDataFormulario },
    notes: { api: 'observacaoMedica' }
}, carregar);

function renderizar() {
    painel.querySelector('.app-table-wrap')?.remove();
    const empty = painel.querySelector('.app-empty');
    if (empty) empty.hidden = internacoes.length > 0;
    if (internacoes.length === 0) return;

    const wrap = document.createElement('div');
    wrap.className = 'app-table-wrap';
    const tabela = document.createElement('table');
    tabela.className = 'app-table';
    tabela.innerHTML = `
        <thead><tr><th>Paciente</th><th>Profissional</th><th>Quarto</th><th>Data de entrada</th><th>Data efetiva de alta</th><th class="app-table__actions">Ações</th></tr></thead>
        <tbody></tbody>`;
    const tbody = tabela.querySelector('tbody');
    internacoes.forEach(internacao => {
        const paciente = pacientes.find(item => item.id === internacao.pacienteId);
        const profissional = profissionais.find(item => item.id === internacao.profissionalId);
        const quartoId = internacao.quartoId ?? internacao.quarto;
        const quarto = quartos.find(item => item.id === quartoId);
        const linha = criarLinhaInternacao(internacao, paciente, profissional, quarto);
        linha.dataset.id = internacao.id;
        tbody.appendChild(linha);
    });
    wrap.appendChild(tabela);
    painel.appendChild(wrap);
    painel.querySelector('.app-record-count').textContent = `${internacoes.length} registro(s)`;
}

async function carregar() {
    [internacoes, pacientes, profissionais, quartos] = await Promise.all([
        requisicaoApi(recurso),
        requisicaoApi('pacientes'),
        requisicaoApi('profissionais'),
        requisicaoApi('quartos')
    ]);
    preencherSelect(form.elements.patient, pacientes, 'Selecione um paciente', item => item.nome);
    preencherSelect(form.elements.professional, profissionais, 'Selecione um profissional', item => item.nome);
    preencherSelect(form.elements.room, quartos, 'Selecione um quarto',
        item => `${item.numeroIdentificacao} (${item.capacidadeAtual ?? 0}/${item.capacidadeMaxima})`);
    renderizar();
}

conectarAcoesTabela(painel, recurso, formulario, () => internacoes, carregar);
carregar().catch(erro => {
    painel.querySelector('.app-empty').hidden = false;
    painel.querySelector('.app-empty strong').textContent = 'Não foi possível carregar as internações';
    painel.querySelector('.app-record-count').textContent = 'Falha ao consultar a API';
    painel.prepend(Object.assign(document.createElement('p'), {
        className: 'app-api-message',
        textContent: erro.message
    }));
});
