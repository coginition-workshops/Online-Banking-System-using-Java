describe('Employee Payroll', () => {
  beforeEach(() => {
    cy.visit('/login');
    cy.get('input[name="username"]').type('admin');
    cy.get('input[name="password"]').type('admin123');
    cy.get('button[type="submit"]').click();
    cy.url().should('include', '/dashboard');
  });

  it('should navigate to Add Payroll page', () => {
    cy.get('a[href="/payroll/add"]').first().click();
    cy.url().should('include', '/payroll/add');
    cy.contains('Add Payroll').should('be.visible');
  });

  it('should display payroll form with all sections', () => {
    cy.visit('/payroll/add');
    cy.contains('Employee Details').should('be.visible');
    cy.contains('Earnings').should('be.visible');
    cy.contains('Deductions').should('be.visible');
    cy.contains('Payment Details').should('be.visible');
  });

  it('should auto-fill employee details on selection', () => {
    cy.visit('/payroll/add');
    cy.get('select[name="employeeName"]').select('Rahul Sharma');
    cy.get('input[name="employeeId"]').should('have.value', 'EMP001');
    cy.get('input[name="department"]').should('have.value', 'Engineering');
  });

  it('should navigate to Payroll List page', () => {
    cy.get('a[href="/payroll/list"]').first().click();
    cy.url().should('include', '/payroll/list');
    cy.contains('Payroll List').should('be.visible');
  });

  it('should display payroll data in the list', () => {
    cy.visit('/payroll/list');
    cy.get('table tbody tr').should('have.length.greaterThan', 0);
    cy.contains('Rahul Sharma').should('be.visible');
  });

  it('should search payroll by employee name', () => {
    cy.visit('/payroll/list');
    cy.get('input[placeholder*="Search"]').type('Rahul');
    cy.get('table tbody tr').should('have.length.greaterThan', 0);
    cy.contains('Rahul Sharma').should('be.visible');
  });

  it('should navigate to Payroll Report page', () => {
    cy.get('a[href="/payroll/report"]').first().click();
    cy.url().should('include', '/payroll/report');
    cy.contains('Payroll Report').should('be.visible');
  });

  it('should display report summary cards', () => {
    cy.visit('/payroll/report');
    cy.contains('Total Payroll Entries').should('be.visible');
    cy.contains('Total Gross Salary').should('be.visible');
    cy.contains('Total Deductions').should('be.visible');
    cy.contains('Total Net Salary').should('be.visible');
  });

  it('should have Download Excel button on report page', () => {
    cy.visit('/payroll/report');
    cy.contains('Download Excel').should('be.visible');
  });

  it('should display department and monthly breakdowns', () => {
    cy.visit('/payroll/report');
    cy.contains('Department Breakdown').should('be.visible');
    cy.contains('Monthly Breakdown').should('be.visible');
    cy.contains('Payment Method Breakdown').should('be.visible');
  });
});
