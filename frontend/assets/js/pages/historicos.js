const painel = document.querySelector('[data-type="lista-historicos"]');

painel.querySelector('.app-record-count').textContent = 'Integração pendente';
painel.querySelector('.app-filters').hidden = true;
painel.querySelector('.app-table__empty').textContent =
    'Aguardando repositório e serviço de consultas de histórico.';
