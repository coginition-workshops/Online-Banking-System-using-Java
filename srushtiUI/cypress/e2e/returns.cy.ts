describe('Sales Return', () => {
  beforeEach(() => {
    cy.login('admin', 'admin123');
  });

  it('should navigate to Add Sales Return page', () => {
    cy.get('.sidebar-nav a[routerLink="/sales-return/add"]').click();
    cy.url().should('include', '/sales-return/add');
    cy.get('h1').should('contain', 'Sales Return');
  });

  it('should add a sales return entry', () => {
    cy.get('.sidebar-nav a[routerLink="/sales-return/add"]').click();
    cy.get('#productName').type('Defective Laptop');
    cy.get('#category').select('Electronics');
    cy.get('#quantity').clear().type('1');
    cy.get('#unitPrice').clear().type('45000');
    cy.get('#customerName').type('John Doe');
    cy.get('#returnDate').type('2026-03-25');
    cy.get('#reason').select('Defective product');
    cy.get('#refundMethod').select('Cash');
    cy.get('button[type="submit"]').click();
    cy.get('.alert-success').should('be.visible');
  });

  it('should navigate to Sales Return List page', () => {
    cy.get('.sidebar-nav a[routerLink="/sales-return/list"]').click();
    cy.url().should('include', '/sales-return/list');
  });

  it('should navigate to Sales Return Report page', () => {
    cy.get('.sidebar-nav a[routerLink="/sales-return/report"]').click();
    cy.url().should('include', '/sales-return/report');
  });
});

describe('Purchase Return', () => {
  beforeEach(() => {
    cy.login('admin', 'admin123');
  });

  it('should navigate to Add Purchase Return page', () => {
    cy.get('.sidebar-nav a[routerLink="/purchase-return/add"]').click();
    cy.url().should('include', '/purchase-return/add');
    cy.get('h1').should('contain', 'Purchase Return');
  });

  it('should add a purchase return entry', () => {
    cy.get('.sidebar-nav a[routerLink="/purchase-return/add"]').click();
    cy.get('#productName').type('Bad Quality Material');
    cy.get('#category').select('Raw Materials');
    cy.get('#quantity').clear().type('5');
    cy.get('#unitPrice').clear().type('500');
    cy.get('#supplierName').type('Supplier Inc');
    cy.get('#returnDate').type('2026-03-25');
    cy.get('#reason').select('Quality issue');
    cy.get('#refundMethod').select('Cash');
    cy.get('button[type="submit"]').click();
    cy.get('.alert-success').should('be.visible');
  });

  it('should navigate to Purchase Return List page', () => {
    cy.get('.sidebar-nav a[routerLink="/purchase-return/list"]').click();
    cy.url().should('include', '/purchase-return/list');
  });

  it('should navigate to Purchase Return Report page', () => {
    cy.get('.sidebar-nav a[routerLink="/purchase-return/report"]').click();
    cy.url().should('include', '/purchase-return/report');
  });
});
