describe('Login Flow', () => {
  beforeEach(() => {
    cy.visit('/login');
  });

  it('should display login page with form', () => {
    cy.get('.login-card').should('be.visible');
    cy.get('h1').should('contain', 'SrushtiUI');
    cy.get('input#username').should('be.visible');
    cy.get('input#password').should('be.visible');
    cy.get('button[type="submit"]').should('contain', 'Login');
  });

  it('should show demo credentials', () => {
    cy.get('.demo-credentials').should('contain', 'admin / admin123');
    cy.get('.demo-credentials').should('contain', 'user / user123');
  });

  it('should show error with empty fields', () => {
    cy.get('button[type="submit"]').click();
    cy.get('.error-message').should('contain', 'Please enter username and password');
  });

  it('should show error with invalid credentials', () => {
    cy.get('input#username').type('wrong');
    cy.get('input#password').type('wrong');
    cy.get('button[type="submit"]').click();
    cy.get('.error-message').should('contain', 'Invalid username or password');
  });

  it('should login as admin and navigate to dashboard', () => {
    cy.get('input#username').type('admin');
    cy.get('input#password').type('admin123');
    cy.get('button[type="submit"]').click();
    cy.url().should('include', '/dashboard');
    cy.get('.user-role').should('contain', 'ADMIN');
    cy.get('.user-name').should('contain', 'System Administrator');
  });

  it('should login as normal user and navigate to dashboard', () => {
    cy.get('input#username').type('user');
    cy.get('input#password').type('user123');
    cy.get('button[type="submit"]').click();
    cy.url().should('include', '/dashboard');
    cy.get('.user-role').should('contain', 'USER');
    cy.get('.user-name').should('contain', 'Normal User');
  });

  it('should logout successfully', () => {
    cy.get('input#username').type('admin');
    cy.get('input#password').type('admin123');
    cy.get('button[type="submit"]').click();
    cy.url().should('include', '/dashboard');
    cy.get('.logout-btn').click();
    cy.url().should('include', '/login');
  });
});
