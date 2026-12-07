const painel = document.querySelector('[data-type="lista-internacoes"]');
const vazio = painel.querySelector('.app-empty');

document.querySelector('form[aria-label="Formulário de internação"]')?.closest('section')?.remove();
document.querySelector('.app-heading a[href="#cadastro"]')?.remove();

vazio.hidden = false;
vazio.querySelector('strong').textContent = 'Integração de internações indisponível';
vazio.querySelector('p').textContent =
    'Aguardando a implementação do repositório e do serviço de internações.';
painel.querySelector('.app-record-count').textContent = 'Integração pendente';
