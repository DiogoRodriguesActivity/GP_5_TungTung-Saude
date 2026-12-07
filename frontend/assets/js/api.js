const API_BASE = '/api';

export async function requisicaoApi(recurso, opcoes = {}) {
    const resposta = await fetch(`${API_BASE}/${recurso}`, {
        headers: {
            Accept: 'application/json',
            ...(opcoes.body ? { 'Content-Type': 'application/json' } : {}),
            ...opcoes.headers
        },
        ...opcoes
    });

    if (resposta.status === 204) return null;

    const corpo = await resposta.json().catch(() => null);
    if (!resposta.ok) {
        throw new Error(corpo?.message ?? `A solicitação falhou (${resposta.status}).`);
    }
    return corpo;
}

export function configurarFormularioApi(form, recurso, campos, aoSalvar, opcoes = {}) {
    let registroAtual = null;
    const botaoSalvar = form.querySelector('button[type="submit"]');
    const textoBotao = botaoSalvar?.textContent;

    form.addEventListener('submit', async evento => {
        evento.preventDefault();
        const dados = {};
        for (const [nomeCampo, configuracao] of Object.entries(campos)) {
            const campo = form.elements.namedItem(nomeCampo);
            if (!campo) continue;
            const valor = campo.value.trim();
            dados[configuracao.api] = configuracao.paraApi
                ? configuracao.paraApi(valor)
                : valor;
        }

        Object.assign(dados, opcoes.dadosExtras?.(form, registroAtual) ?? {});

        try {
            const caminho = registroAtual
                ? `${recurso}/${encodeURIComponent(registroAtual.id)}`
                : recurso;
            const salvo = await requisicaoApi(caminho, {
                method: registroAtual ? 'PUT' : 'POST',
                body: JSON.stringify(dados)
            });
            form.reset();
            registroAtual = null;
            if (botaoSalvar) botaoSalvar.textContent = textoBotao;
            mostrarMensagem(form, 'Registro salvo com sucesso.', 'sucesso');
            await aoSalvar(salvo);
        } catch (erro) {
            mostrarMensagem(form, erro.message, 'erro');
        }
    });

    form.addEventListener('reset', () => {
        window.setTimeout(() => {
            registroAtual = null;
            if (botaoSalvar) botaoSalvar.textContent = textoBotao;
        }, 0);
    });

    return {
        editar(registro) {
            registroAtual = registro;
            for (const [nomeCampo, configuracao] of Object.entries(campos)) {
                const campo = form.elements.namedItem(nomeCampo);
                if (!campo) continue;
                let valor = registro[configuracao.api] ?? '';
                if (configuracao.paraFormulario) {
                    valor = configuracao.paraFormulario(String(valor));
                }
                campo.value = valor;
            }
            if (botaoSalvar) botaoSalvar.textContent = 'Atualizar';
            form.scrollIntoView({ behavior: 'smooth', block: 'center' });
        }
    };
}

export function conectarAcoesTabela(painel, recurso, formulario, obterRegistros, atualizar) {
    painel.addEventListener('click', async evento => {
        const botao = evento.target.closest('button[data-action]');
        if (!botao) return;
        const linha = botao.closest('tr[data-id]');
        if (!linha) return;

        const registro = obterRegistros().find(item => String(item.id) === linha.dataset.id);
        if (!registro) return;

        if (botao.dataset.action === 'editar') {
            formulario.editar(registro);
            return;
        }
        if (botao.dataset.action !== 'excluir'
                || !window.confirm('Deseja realmente excluir este registro?')) return;

        try {
            await requisicaoApi(`${recurso}/${encodeURIComponent(registro.id)}`, { method: 'DELETE' });
            await atualizar();
        } catch (erro) {
            mostrarMensagem(painel, erro.message, 'erro');
        }
    });
}

export function mostrarMensagem(elemento, mensagem, tipo) {
    let aviso = elemento.querySelector(':scope > .app-api-message');
    if (!aviso) {
        aviso = document.createElement('p');
        aviso.className = 'app-api-message';
        elemento.prepend(aviso);
    }
    aviso.setAttribute('role', tipo === 'erro' ? 'alert' : 'status');
    aviso.textContent = mensagem;
    aviso.dataset.tipo = tipo;
}

export function formatarDataFormulario(valor) {
    if (/^\d{2}\/\d{2}\/\d{4}$/.test(valor)) {
        const [dia, mes, ano] = valor.split('/');
        return `${ano}-${mes}-${dia}`;
    }
    return valor;
}

export function preencherSelect(select, itens, textoInicial, rotulo) {
    select.replaceChildren(new Option(textoInicial, ''));
    for (const item of itens) {
        select.add(new Option(rotulo(item), item.id));
    }
}

export function configurarBuscaTabela(painel) {
    const busca = painel.querySelector('input[type="search"]');
    if (!busca) return;

    busca.addEventListener('input', () => {
        const termo = busca.value.trim().toLocaleLowerCase();
        const linhas = [...painel.querySelectorAll('.app-table-wrap tbody tr')];
        let visiveis = 0;
        linhas.forEach(linha => {
            linha.hidden = !linha.textContent.toLocaleLowerCase().includes(termo);
            if (!linha.hidden) visiveis++;
        });
        const contador = painel.querySelector('.app-record-count');
        if (contador) contador.textContent = `${visiveis} registro(s)`;
    });
}
