const painel = document.querySelector('[data-type="lista-consultas"]');
const vazio = painel.querySelector('.app-empty');

document.querySelector('form[aria-label="Formulário de consulta"]')?.closest('section')?.remove();
document.querySelector('.app-heading a[href="#cadastro"]')?.remove();

vazio.hidden = false;
vazio.querySelector('strong').textContent = 'Integração de consultas indisponível';
vazio.querySelector('p').textContent =
    'O serviço de agendamento existe, mas as entidades JPA de consulta e profissional precisam de construtores protegidos sem argumentos para permitir a persistência.';
painel.querySelector('.app-record-count').textContent = 'Integração bloqueada';
