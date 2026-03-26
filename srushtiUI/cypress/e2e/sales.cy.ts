describe('Sales Management', () => {
  beforeEach(() => {
    cy.login('admin', 'admin123');
  });

  it('should navigate to Add Sales page', () => {
    cy.get('.sidebar-nav a[routerLink="/sales/add"]').click();
    cy.url().should('include', '/sales/add');
    cy.get('h1').should('contain', 'Add Sales');
  });

  it('should add a sales entry', () => {
    cy.get('.sidebar-nav a[routerLink="/sales/add"]').click();
    cy.get('#productName').type('Test Laptop');
    cy.get('#category').select('Electronics');
    cy.get('#quantity').clear().type('5');
    cy.get('#unitPrice').clear().type('45000');
    cy.get('#customerName').type('John Doe');
    cy.get('#salesDate').type('2026-03-25');
    cy.get('#paymentMethod').select('Cash');
    cy.get('button[type="submit"]').click();
    cy.get('.alert-success').should('be.visible');
  });

  it('should navigate to Sales List page', () => {
    cy.get('.sidebar-nav a[routerLink="/sales/list"]').click();
    cy.url().should('include', '/sales/list');
    cy.get('h1').should('contain', 'Sales');
  });

  it('should navigate to Sales Report page', () => {
    cy.get('.sidebar-nav a[routerLink="/sales/report"]').click();
    cy.url().should('include', '/sales/report');
    cy.get('h1').should('contain', 'Sales Report');
  });
});

describe('Purchase Management', () => {
  beforeEach(() => {
    cy.login('admin', 'admin123');
  });

  it('should navigate to Purchase Entry page', () => {
    cy.get('.sidebar-nav a[routerLink="/purchase/entry"]').click();
    cy.url().should('include', '/purchase/entry');
    cy.get('h1').should('contain', 'Purchase');
  });

  it('should add a purchase entry', () => {
    cy.get('.sidebar-nav a[routerLink="/purchase/entry"]').click();
    cy.get('#productName').type('Raw Material');
    cy.get('#category').select('Raw Materials');
    cy.get('#quantity').clear().type('10');
    cy.get('#unitPrice').clear().type('500');
    cy.get('#supplierName').type('Supplier Inc');
    cy.get('#purchaseDate').type('2026-03-25');
    cy.get('#paymentMethod').select('Cash');
    cy.get('button[type="submit"]').click();
    cy.get('.alert-success').should('be.visible');
  });

  it('should navigate to Purchase List page', () => {
    cy.get('.sidebar-nav a[routerLink="/purchase/list"]').click();
    cy.url().should('include', '/purchase/list');
    cy.get('h1').should('contain', 'Purchase');
  });

  it('should navigate to Purchase Report page', () => {
    cy.get('.sidebar-nav a[routerLink="/purchase/report"]').click();
    cy.url().should('include', '/purchase/report');
    cy.get('h1').should('contain', 'Purchase Report');
  });
});
