const painel = document.querySelector('[data-type="lista-profissionais"]');
const vazio = painel.querySelector('.app-empty');

document.querySelector('form[aria-label="Formulário de profissional"]')?.closest('section')?.remove();
document.querySelector('.app-heading a[href="#cadastro"]')?.remove();

vazio.hidden = false;
vazio.querySelector('strong').textContent = 'Integração de profissionais indisponível';
vazio.querySelector('p').textContent =
    'Aguardando repositório e mapeamento JPA utilizável para as subclasses de profissionais.';
painel.querySelector('.app-record-count').textContent = 'Integração bloqueada';
