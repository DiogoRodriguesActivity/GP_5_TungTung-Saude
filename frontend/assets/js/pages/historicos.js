import { requisicaoApi } from '../api.js';
import { criarLinhaHistorico } from '../componentes/linha-historico.js';

async function carregar() {
    const [historicos, pacientes, profissionais] = await Promise.all([
        requisicaoApi('historicos'),
        requisicaoApi('pacientes'),
        requisicaoApi('profissionais')
    ]);
    const painel = document.querySelector('[data-type="lista-historicos"]');
    const empty = painel.querySelector('.app-empty');
    if (empty) empty.hidden = historicos.length > 0;
    const filtroPaciente = painel.querySelector('select[aria-label="Filtrar por paciente"]');
    filtroPaciente.replaceChildren(new Option('Todos os pacientes', ''));
    pacientes.forEach(paciente => filtroPaciente.add(new Option(paciente.nome, paciente.id)));

    if (historicos.length === 0) {
        const tabelaVazia = painel.querySelector('.app-table-wrap');
        if (tabelaVazia) tabelaVazia.hidden = false;
        painel.querySelector('.app-record-count').textContent = '0 registro(s)';
        return;
    }

    painel.querySelector('.app-table-wrap')?.remove();
    const wrap = document.createElement('div');
    wrap.className = 'app-table-wrap';
    const tabela = document.createElement('table');
    tabela.className = 'app-table';
    tabela.innerHTML = `
        <thead><tr><th>Data</th><th>Tipo</th><th>Paciente</th><th>Profissional</th><th>Resumo</th></tr></thead>
        <tbody></tbody>`;
    const tbody = tabela.querySelector('tbody');
    historicos.forEach(historico => {
        const paciente = pacientes.find(item => item.id === historico.pacienteId);
        const profissional = profissionais.find(item => item.id === historico.profissionalId);
        const linha = criarLinhaHistorico(historico, paciente, profissional);
        linha.dataset.pacienteId = historico.pacienteId;
        const tipo = document.createElement('td');
        tipo.textContent = historico.tipo ?? 'Atendimento';
        linha.insertBefore(tipo, linha.children[1]);
        tbody.appendChild(linha);
    });
    wrap.appendChild(tabela);
    painel.appendChild(wrap);
    painel.querySelector('.app-record-count').textContent = `${historicos.length} registro(s)`;

    const filtrar = () => {
        const termo = painel.querySelector('input[type="search"]').value.trim().toLocaleLowerCase();
        let visiveis = 0;
        tbody.querySelectorAll('tr').forEach(linha => {
            const correspondePaciente = !filtroPaciente.value
                || filtroPaciente.value === linha.dataset.pacienteId;
            const correspondeTexto = linha.textContent.toLocaleLowerCase().includes(termo);
            linha.hidden = !correspondePaciente || !correspondeTexto;
            if (!linha.hidden) visiveis++;
        });
        painel.querySelector('.app-record-count').textContent = `${visiveis} registro(s)`;
    };
    filtroPaciente.addEventListener('change', filtrar);
    painel.querySelector('input[type="search"]').addEventListener('input', filtrar);
}

carregar().catch(erro => {
    const painel = document.querySelector('[data-type="lista-historicos"]');
    painel.querySelector('.app-record-count').textContent = 'Falha ao consultar a API';
    painel.prepend(Object.assign(document.createElement('p'), {
        className: 'app-api-message',
        role: 'alert',
        textContent: erro.message
    }));
});
