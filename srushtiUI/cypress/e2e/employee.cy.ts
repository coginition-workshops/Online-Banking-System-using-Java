describe('Employee Management', () => {
  beforeEach(() => {
    cy.visit('/login');
    cy.get('input[name="username"]').type('admin');
    cy.get('input[name="password"]').type('admin123');
    cy.get('button[type="submit"]').click();
    cy.url().should('include', '/dashboard');
  });

  it('should navigate to Add Employee page', () => {
    cy.get('a[href="/employee/add"]').first().click();
    cy.url().should('include', '/employee/add');
    cy.contains('Add Employee').should('be.visible');
  });

  it('should display employee form with all fields', () => {
    cy.visit('/employee/add');
    cy.get('input[name="employeeName"]').should('exist');
    cy.get('input[name="employeeId"]').should('exist');
    cy.get('select[name="department"]').should('exist');
    cy.get('input[name="designation"]').should('exist');
    cy.get('input[name="email"]').should('exist');
    cy.get('input[name="phone"]').should('exist');
    cy.get('input[name="joiningDate"]').should('exist');
    cy.get('input[name="salary"]').should('exist');
    cy.get('select[name="status"]').should('exist');
  });

  it('should add a new employee successfully', () => {
    cy.visit('/employee/add');
    cy.get('input[name="employeeName"]').type('Cypress Test Employee');
    cy.get('input[name="employeeId"]').type('EMP999');
    cy.get('select[name="department"]').select('Engineering');
    cy.get('input[name="designation"]').type('QA Engineer');
    cy.get('input[name="email"]').type('cypress@company.com');
    cy.get('input[name="phone"]').type('9876543210');
    cy.get('input[name="joiningDate"]').type('2026-03-25');
    cy.get('input[name="salary"]').clear().type('70000');
    cy.get('select[name="status"]').select('Active');
    cy.get('button[type="submit"]').click();
    cy.contains('Employee added successfully').should('be.visible');
  });

  it('should navigate to Employee List page', () => {
    cy.get('a[href="/employee/list"]').first().click();
    cy.url().should('include', '/employee/list');
    cy.contains('Employee List').should('be.visible');
  });

  it('should display employee data in the list', () => {
    cy.visit('/employee/list');
    cy.get('table tbody tr').should('have.length.greaterThan', 0);
    cy.contains('Rahul Sharma').should('be.visible');
  });

  it('should search employees by name', () => {
    cy.visit('/employee/list');
    cy.get('input[placeholder*="Search"]').type('Rahul');
    cy.get('table tbody tr').should('have.length.greaterThan', 0);
    cy.contains('Rahul Sharma').should('be.visible');
  });

  it('should navigate to Employee Report page', () => {
    cy.get('a[href="/employee/report"]').first().click();
    cy.url().should('include', '/employee/report');
    cy.contains('Employee Report').should('be.visible');
  });

  it('should display report summary cards', () => {
    cy.visit('/employee/report');
    cy.contains('Total Employees').should('be.visible');
    cy.contains('Total Salary').should('be.visible');
    cy.contains('Active Employees').should('be.visible');
    cy.contains('Average Salary').should('be.visible');
  });

  it('should have Download Excel button on report page', () => {
    cy.visit('/employee/report');
    cy.contains('Download Excel').should('be.visible');
  });
});
