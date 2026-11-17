describe(__filename, function () {
  it('Styles the translation preview like the GREL preview', function () {
    cy.loadAndVisitProject('food.mini');
    cy.intercept('POST', '**/command/core/preview-translation', (request) => {
      const data =
        typeof request.body === 'string' ? Object.fromEntries(new URLSearchParams(request.body)) : request.body;
      request.reply(
        data.action === 'readiness'
          ? { code: 'ok', languages: { en: ['fr'] } }
          : {
              code: 'ok',
              results: [{ value: 'Beurre,\navec sel' }, { error: 'Translation unavailable' }, { value: '' }],
            }
      );
    }).as('translation');

    cy.columnActionClick('Shrt_Desc', ['Edit column', 'Translate column…']);
    cy.waitForDialogPanel();
    cy.wait('@translation');
    cy.get('#translationSource').select('en');
    cy.get('#translationTarget').select('fr');
    cy.wait('@translation');

    cy.get('.translation-preview-table').within(() => {
      cy.get('th').first().should('have.text', 'Shrt_Desc');
      cy.get('th').each(($cell) => {
        cy.wrap($cell).should('have.css', 'background-color', 'rgb(221, 221, 221)');
        cy.wrap($cell).should('have.css', 'border-top-style', 'none');
      });
      cy.get('tr').eq(1).find('td').first().should('have.text', 'BUTTER,WITH SALT');
      cy.get('tr').eq(1).find('td').last().should('have.text', 'Beurre,\navec sel');
      cy.get('tr').eq(2).find('td').last().should('have.text', 'Translation unavailable');
      cy.get('tr').eq(3).find('td').last().should('be.empty');
      cy.get('td').each(($cell) => {
        cy.wrap($cell).should('have.css', 'border-top', '1px solid rgb(204, 204, 204)');
      });
      cy.get('td, th').each(($cell) => {
        ['top', 'right', 'bottom', 'left'].forEach((side) => {
          cy.wrap($cell).should('have.css', `padding-${side}`, '5px');
        });
      });
    });
    cy.get('.dialog-frame button[bind="cancelButton"]').click();
  });
});
