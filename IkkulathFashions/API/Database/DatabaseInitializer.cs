using Microsoft.Data.Sqlite;
using Dapper;

namespace IkkulathFashions.API.Database;

public static class DatabaseInitializer
{
    public static void Initialize(string connectionString)
    {
        using var connection = new SqliteConnection(connectionString);
        connection.Open();

        connection.Execute(@"
            CREATE TABLE IF NOT EXISTS Users (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                Username TEXT NOT NULL UNIQUE,
                PasswordHash TEXT NOT NULL,
                FullName TEXT NOT NULL,
                Role TEXT NOT NULL DEFAULT 'Employee',
                IsActive INTEGER NOT NULL DEFAULT 1,
                CreatedAt TEXT NOT NULL DEFAULT (datetime('now'))
            );

            CREATE TABLE IF NOT EXISTS Categories (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                Name TEXT NOT NULL UNIQUE,
                Description TEXT
            );

            CREATE TABLE IF NOT EXISTS Products (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                Name TEXT NOT NULL,
                Description TEXT,
                CategoryId INTEGER NOT NULL,
                UnitPrice REAL NOT NULL DEFAULT 0,
                SKU TEXT,
                ReorderLevel INTEGER NOT NULL DEFAULT 10,
                IsActive INTEGER NOT NULL DEFAULT 1,
                FOREIGN KEY (CategoryId) REFERENCES Categories(Id)
            );

            CREATE TABLE IF NOT EXISTS Customers (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                Name TEXT NOT NULL,
                Phone TEXT,
                Email TEXT,
                Address TEXT
            );

            CREATE TABLE IF NOT EXISTS Suppliers (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                Name TEXT NOT NULL,
                Phone TEXT,
                Email TEXT,
                Address TEXT,
                ContactPerson TEXT
            );

            CREATE TABLE IF NOT EXISTS Employees (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                Name TEXT NOT NULL,
                Phone TEXT,
                Email TEXT,
                Address TEXT,
                Designation TEXT,
                BasicSalary REAL NOT NULL DEFAULT 0,
                JoinDate TEXT NOT NULL,
                IsActive INTEGER NOT NULL DEFAULT 1
            );

            CREATE TABLE IF NOT EXISTS Sales (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                InvoiceNumber TEXT NOT NULL UNIQUE,
                CustomerId INTEGER NOT NULL,
                SaleDate TEXT NOT NULL DEFAULT (datetime('now')),
                SubTotal REAL NOT NULL DEFAULT 0,
                TaxAmount REAL NOT NULL DEFAULT 0,
                DiscountAmount REAL NOT NULL DEFAULT 0,
                TotalAmount REAL NOT NULL DEFAULT 0,
                Notes TEXT,
                CreatedBy TEXT NOT NULL,
                FOREIGN KEY (CustomerId) REFERENCES Customers(Id)
            );

            CREATE TABLE IF NOT EXISTS SaleItems (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                SaleId INTEGER NOT NULL,
                ProductId INTEGER NOT NULL,
                Quantity INTEGER NOT NULL,
                UnitPrice REAL NOT NULL,
                Discount REAL NOT NULL DEFAULT 0,
                Total REAL NOT NULL,
                FOREIGN KEY (SaleId) REFERENCES Sales(Id),
                FOREIGN KEY (ProductId) REFERENCES Products(Id)
            );

            CREATE TABLE IF NOT EXISTS SalesReturns (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                ReturnNumber TEXT NOT NULL UNIQUE,
                SaleId INTEGER NOT NULL,
                CustomerId INTEGER NOT NULL,
                ReturnDate TEXT NOT NULL DEFAULT (datetime('now')),
                TotalAmount REAL NOT NULL DEFAULT 0,
                Reason TEXT,
                CreatedBy TEXT NOT NULL,
                FOREIGN KEY (SaleId) REFERENCES Sales(Id),
                FOREIGN KEY (CustomerId) REFERENCES Customers(Id)
            );

            CREATE TABLE IF NOT EXISTS SalesReturnItems (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                SalesReturnId INTEGER NOT NULL,
                ProductId INTEGER NOT NULL,
                Quantity INTEGER NOT NULL,
                UnitPrice REAL NOT NULL,
                Total REAL NOT NULL,
                FOREIGN KEY (SalesReturnId) REFERENCES SalesReturns(Id),
                FOREIGN KEY (ProductId) REFERENCES Products(Id)
            );

            CREATE TABLE IF NOT EXISTS Purchases (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                PurchaseNumber TEXT NOT NULL UNIQUE,
                SupplierId INTEGER NOT NULL,
                PurchaseDate TEXT NOT NULL DEFAULT (datetime('now')),
                SubTotal REAL NOT NULL DEFAULT 0,
                TaxAmount REAL NOT NULL DEFAULT 0,
                TotalAmount REAL NOT NULL DEFAULT 0,
                Notes TEXT,
                CreatedBy TEXT NOT NULL,
                FOREIGN KEY (SupplierId) REFERENCES Suppliers(Id)
            );

            CREATE TABLE IF NOT EXISTS PurchaseItems (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                PurchaseId INTEGER NOT NULL,
                ProductId INTEGER NOT NULL,
                Quantity INTEGER NOT NULL,
                CostPrice REAL NOT NULL,
                Total REAL NOT NULL,
                FOREIGN KEY (PurchaseId) REFERENCES Purchases(Id),
                FOREIGN KEY (ProductId) REFERENCES Products(Id)
            );

            CREATE TABLE IF NOT EXISTS PurchaseReturns (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                ReturnNumber TEXT NOT NULL UNIQUE,
                PurchaseId INTEGER NOT NULL,
                SupplierId INTEGER NOT NULL,
                ReturnDate TEXT NOT NULL DEFAULT (datetime('now')),
                TotalAmount REAL NOT NULL DEFAULT 0,
                Reason TEXT,
                CreatedBy TEXT NOT NULL,
                FOREIGN KEY (PurchaseId) REFERENCES Purchases(Id),
                FOREIGN KEY (SupplierId) REFERENCES Suppliers(Id)
            );

            CREATE TABLE IF NOT EXISTS PurchaseReturnItems (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                PurchaseReturnId INTEGER NOT NULL,
                ProductId INTEGER NOT NULL,
                Quantity INTEGER NOT NULL,
                CostPrice REAL NOT NULL,
                Total REAL NOT NULL,
                FOREIGN KEY (PurchaseReturnId) REFERENCES PurchaseReturns(Id),
                FOREIGN KEY (ProductId) REFERENCES Products(Id)
            );

            CREATE TABLE IF NOT EXISTS Stock (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                ProductId INTEGER NOT NULL UNIQUE,
                Quantity INTEGER NOT NULL DEFAULT 0,
                LastUpdated TEXT NOT NULL DEFAULT (datetime('now')),
                FOREIGN KEY (ProductId) REFERENCES Products(Id)
            );

            CREATE TABLE IF NOT EXISTS StockMovements (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                ProductId INTEGER NOT NULL,
                MovementType TEXT NOT NULL,
                ReferenceId INTEGER NOT NULL,
                ReferenceNumber TEXT,
                QuantityChange INTEGER NOT NULL,
                BalanceAfter INTEGER NOT NULL,
                MovementDate TEXT NOT NULL DEFAULT (datetime('now')),
                FOREIGN KEY (ProductId) REFERENCES Products(Id)
            );

            CREATE TABLE IF NOT EXISTS Salaries (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                EmployeeId INTEGER NOT NULL,
                Month INTEGER NOT NULL,
                Year INTEGER NOT NULL,
                BasicSalary REAL NOT NULL,
                Allowances REAL NOT NULL DEFAULT 0,
                Deductions REAL NOT NULL DEFAULT 0,
                NetSalary REAL NOT NULL,
                PaidDate TEXT,
                Status TEXT NOT NULL DEFAULT 'Pending',
                Notes TEXT,
                FOREIGN KEY (EmployeeId) REFERENCES Employees(Id),
                UNIQUE(EmployeeId, Month, Year)
            );

            CREATE TABLE IF NOT EXISTS Bills (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                BillNumber TEXT NOT NULL UNIQUE,
                SaleId INTEGER NOT NULL,
                CustomerId INTEGER NOT NULL,
                BillDate TEXT NOT NULL DEFAULT (datetime('now')),
                SubTotal REAL NOT NULL DEFAULT 0,
                TaxPercent REAL NOT NULL DEFAULT 0,
                TaxAmount REAL NOT NULL DEFAULT 0,
                DiscountAmount REAL NOT NULL DEFAULT 0,
                TotalAmount REAL NOT NULL DEFAULT 0,
                PaymentMethod TEXT NOT NULL DEFAULT 'Cash',
                Notes TEXT,
                FOREIGN KEY (SaleId) REFERENCES Sales(Id),
                FOREIGN KEY (CustomerId) REFERENCES Customers(Id)
            );

            CREATE TABLE IF NOT EXISTS BillItems (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                BillId INTEGER NOT NULL,
                ProductId INTEGER NOT NULL,
                Quantity INTEGER NOT NULL,
                UnitPrice REAL NOT NULL,
                Discount REAL NOT NULL DEFAULT 0,
                Total REAL NOT NULL,
                FOREIGN KEY (BillId) REFERENCES Bills(Id),
                FOREIGN KEY (ProductId) REFERENCES Products(Id)
            );
        ");

        SeedData(connection);
    }

    private static void SeedData(SqliteConnection connection)
    {
        var userCount = connection.ExecuteScalar<int>("SELECT COUNT(*) FROM Users");
        if (userCount > 0) return;

        var adminHash = BCrypt.Net.BCrypt.HashPassword("admin123");
        connection.Execute(
            "INSERT INTO Users (Username, PasswordHash, FullName, Role) VALUES (@Username, @PasswordHash, @FullName, @Role)",
            new { Username = "admin", PasswordHash = adminHash, FullName = "Administrator", Role = "Admin" });

        var empHash = BCrypt.Net.BCrypt.HashPassword("emp123");
        connection.Execute(
            "INSERT INTO Users (Username, PasswordHash, FullName, Role) VALUES (@Username, @PasswordHash, @FullName, @Role)",
            new { Username = "employee", PasswordHash = empHash, FullName = "John Employee", Role = "Employee" });

        connection.Execute("INSERT INTO Categories (Name, Description) VALUES ('Men''s Wear', 'Men''s clothing and accessories')");
        connection.Execute("INSERT INTO Categories (Name, Description) VALUES ('Women''s Wear', 'Women''s clothing and accessories')");
        connection.Execute("INSERT INTO Categories (Name, Description) VALUES ('Kids'' Wear', 'Children''s clothing')");
        connection.Execute("INSERT INTO Categories (Name, Description) VALUES ('Accessories', 'Fashion accessories')");

        connection.Execute("INSERT INTO Products (Name, Description, CategoryId, UnitPrice, SKU, ReorderLevel) VALUES ('Men''s Formal Shirt', 'Premium cotton formal shirt', 1, 1200.00, 'MFS-001', 20)");
        connection.Execute("INSERT INTO Products (Name, Description, CategoryId, UnitPrice, SKU, ReorderLevel) VALUES ('Men''s Casual T-Shirt', 'Comfortable casual t-shirt', 1, 800.00, 'MCT-001', 25)");
        connection.Execute("INSERT INTO Products (Name, Description, CategoryId, UnitPrice, SKU, ReorderLevel) VALUES ('Women''s Kurti', 'Designer cotton kurti', 2, 1500.00, 'WK-001', 15)");
        connection.Execute("INSERT INTO Products (Name, Description, CategoryId, UnitPrice, SKU, ReorderLevel) VALUES ('Women''s Saree', 'Silk saree with border', 2, 3500.00, 'WS-001', 10)");
        connection.Execute("INSERT INTO Products (Name, Description, CategoryId, UnitPrice, SKU, ReorderLevel) VALUES ('Kids'' T-Shirt', 'Printed kids t-shirt', 3, 450.00, 'KT-001', 30)");
        connection.Execute("INSERT INTO Products (Name, Description, CategoryId, UnitPrice, SKU, ReorderLevel) VALUES ('Fashion Watch', 'Analog wrist watch', 4, 2500.00, 'FW-001', 10)");

        for (int i = 1; i <= 6; i++)
        {
            connection.Execute("INSERT INTO Stock (ProductId, Quantity) VALUES (@ProductId, @Quantity)",
                new { ProductId = i, Quantity = 50 });
        }

        connection.Execute("INSERT INTO Customers (Name, Phone, Email, Address) VALUES ('Walk-in Customer', '0000000000', '', 'N/A')");
        connection.Execute("INSERT INTO Customers (Name, Phone, Email, Address) VALUES ('Raj Kumar', '9876543210', 'raj@email.com', '123 MG Road, Bangalore')");
        connection.Execute("INSERT INTO Customers (Name, Phone, Email, Address) VALUES ('Priya Sharma', '9876543211', 'priya@email.com', '456 Anna Nagar, Chennai')");

        connection.Execute("INSERT INTO Suppliers (Name, Phone, Email, Address, ContactPerson) VALUES ('Fashion Hub Pvt Ltd', '9988776655', 'info@fashionhub.com', 'Textile Market, Mumbai', 'Ravi Patel')");
        connection.Execute("INSERT INTO Suppliers (Name, Phone, Email, Address, ContactPerson) VALUES ('Silk Palace', '9988776656', 'sales@silkpalace.com', 'Silk Street, Kanchipuram', 'Suresh Kumar')");

        connection.Execute("INSERT INTO Employees (Name, Phone, Email, Address, Designation, BasicSalary, JoinDate) VALUES ('Anitha S', '9876500001', 'anitha@ikkulath.com', 'Trivandrum', 'Sales Manager', 35000, '2023-01-15')");
        connection.Execute("INSERT INTO Employees (Name, Phone, Email, Address, Designation, BasicSalary, JoinDate) VALUES ('Binu K', '9876500002', 'binu@ikkulath.com', 'Kochi', 'Sales Executive', 22000, '2023-06-01')");
        connection.Execute("INSERT INTO Employees (Name, Phone, Email, Address, Designation, BasicSalary, JoinDate) VALUES ('Deepa M', '9876500003', 'deepa@ikkulath.com', 'Calicut', 'Cashier', 20000, '2024-02-10')");
    }
}
