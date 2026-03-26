describe('Stock Management', () => {
  beforeEach(() => {
    cy.login('admin', 'admin123');
  });

  it('should navigate to Add Stock page', () => {
    cy.get('.sidebar-nav a[routerLink="/stock/add"]').click();
    cy.url().should('include', '/stock/add');
    cy.get('h1').should('contain', 'Add Stock');
  });

  it('should add a stock entry', () => {
    cy.get('.sidebar-nav a[routerLink="/stock/add"]').click();
    cy.get('#productName').type('Test Monitor');
    cy.get('#category').select('Electronics');
    cy.get('#quantity').clear().type('20');
    cy.get('#unitPrice').clear().type('15000');
    cy.get('#supplierName').type('TechSupplier');
    cy.get('#location').select('Warehouse A');
    cy.get('#stockDate').type('2026-03-25');
    cy.get('#status').select('In Stock');
    cy.get('button[type="submit"]').click();
    cy.get('.alert-success').should('be.visible');
  });

  it('should show error when required fields are empty', () => {
    cy.get('.sidebar-nav a[routerLink="/stock/add"]').click();
    cy.get('button[type="submit"]').click();
    cy.get('.alert-error').should('be.visible');
  });

  it('should navigate to Stock List page', () => {
    cy.get('.sidebar-nav a[routerLink="/stock/list"]').click();
    cy.url().should('include', '/stock/list');
    cy.get('h1').should('contain', 'Stock');
  });

  it('should navigate to Stock Report page', () => {
    cy.get('.sidebar-nav a[routerLink="/stock/report"]').click();
    cy.url().should('include', '/stock/report');
    cy.get('h1').should('contain', 'Stock Report');
  });

  it('should navigate from Add Stock to Stock List via button', () => {
    cy.get('.sidebar-nav a[routerLink="/stock/add"]').click();
    cy.get('button').contains('View Stock List').click();
    cy.url().should('include', '/stock/list');
  });
});
