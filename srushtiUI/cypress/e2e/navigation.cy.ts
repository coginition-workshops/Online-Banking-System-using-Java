describe('Navigation and Role-Based Access', () => {
  it('should redirect unauthenticated users to login', () => {
    cy.visit('/dashboard');
    cy.url().should('include', '/login');
  });

  it('should show admin-only menu for admin users', () => {
    cy.login('admin', 'admin123');
    cy.get('a[routerLink="/user-registration"]').should('exist');
  });

  it('should hide admin-only menu for normal users', () => {
    cy.login('user', 'user123');
    cy.get('a[routerLink="/user-registration"]').should('not.exist');
  });

  it('should display sidebar with all navigation sections', () => {
    cy.login('admin', 'admin123');
    cy.get('.sidebar-nav').should('be.visible');
    cy.get('a[routerLink="/dashboard"]').should('exist');
    cy.get('a[routerLink="/sales/add"]').should('exist');
    cy.get('a[routerLink="/sales/list"]').should('exist');
    cy.get('a[routerLink="/sales/report"]').should('exist');
    cy.get('a[routerLink="/purchase/entry"]').should('exist');
    cy.get('a[routerLink="/purchase/list"]').should('exist');
    cy.get('a[routerLink="/purchase/report"]').should('exist');
    cy.get('a[routerLink="/sales-return/add"]').should('exist');
    cy.get('a[routerLink="/sales-return/list"]').should('exist');
    cy.get('a[routerLink="/sales-return/report"]').should('exist');
    cy.get('a[routerLink="/purchase-return/add"]').should('exist');
    cy.get('a[routerLink="/purchase-return/list"]').should('exist');
    cy.get('a[routerLink="/purchase-return/report"]').should('exist');
    cy.get('a[routerLink="/stock/add"]').should('exist');
    cy.get('a[routerLink="/stock/list"]').should('exist');
    cy.get('a[routerLink="/stock/report"]').should('exist');
  });

  it('should display dashboard with summary cards', () => {
    cy.login('admin', 'admin123');
    cy.get('.stat-card, .summary-card, .dashboard-card').should('have.length.greaterThan', 0);
  });

  it('should display footer with copyright text', () => {
    cy.login('admin', 'admin123');
    cy.get('.app-footer').should('contain', 'Copyright');
    cy.get('.app-footer').should('contain', 'Sudeesh I G');
  });

  it('should toggle sidebar collapse', () => {
    cy.login('admin', 'admin123');
    cy.get('.toggle-btn').first().click();
    cy.get('.app-layout').should('have.class', 'sidebar-collapsed');
    cy.get('.toggle-btn').first().click();
    cy.get('.app-layout').should('not.have.class', 'sidebar-collapsed');
  });
});
