using Dapper;
using Microsoft.Data.Sqlite;

namespace SrushtiAPI.Data;

public class DatabaseInitializer
{
    private readonly string _connectionString;

    public DatabaseInitializer(string connectionString)
    {
        _connectionString = connectionString;
    }

    public void Initialize()
    {
        using var connection = new SqliteConnection(_connectionString);
        connection.Open();

        connection.Execute(@"
            CREATE TABLE IF NOT EXISTS Users (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                Username TEXT NOT NULL UNIQUE,
                Password TEXT NOT NULL,
                Role TEXT NOT NULL DEFAULT 'user',
                FullName TEXT NOT NULL DEFAULT '',
                Email TEXT NOT NULL DEFAULT ''
            );

            CREATE TABLE IF NOT EXISTS Sales (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                ProductName TEXT NOT NULL,
                Category TEXT NOT NULL DEFAULT '',
                Quantity INTEGER NOT NULL DEFAULT 0,
                UnitPrice REAL NOT NULL DEFAULT 0,
                TotalAmount REAL NOT NULL DEFAULT 0,
                CustomerName TEXT NOT NULL DEFAULT '',
                PaymentMethod TEXT NOT NULL DEFAULT '',
                SalesDate TEXT NOT NULL DEFAULT '',
                Remarks TEXT NOT NULL DEFAULT ''
            );

            CREATE TABLE IF NOT EXISTS Purchases (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                ProductName TEXT NOT NULL,
                Category TEXT NOT NULL DEFAULT '',
                Quantity INTEGER NOT NULL DEFAULT 0,
                UnitPrice REAL NOT NULL DEFAULT 0,
                TotalAmount REAL NOT NULL DEFAULT 0,
                SupplierName TEXT NOT NULL DEFAULT '',
                PaymentMethod TEXT NOT NULL DEFAULT '',
                PurchaseDate TEXT NOT NULL DEFAULT '',
                Remarks TEXT NOT NULL DEFAULT ''
            );

            CREATE TABLE IF NOT EXISTS SalesReturns (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                ProductName TEXT NOT NULL,
                Category TEXT NOT NULL DEFAULT '',
                Quantity INTEGER NOT NULL DEFAULT 0,
                UnitPrice REAL NOT NULL DEFAULT 0,
                TotalAmount REAL NOT NULL DEFAULT 0,
                CustomerName TEXT NOT NULL DEFAULT '',
                Reason TEXT NOT NULL DEFAULT '',
                RefundMethod TEXT NOT NULL DEFAULT '',
                ReturnDate TEXT NOT NULL DEFAULT '',
                Remarks TEXT NOT NULL DEFAULT ''
            );

            CREATE TABLE IF NOT EXISTS PurchaseReturns (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                ProductName TEXT NOT NULL,
                Category TEXT NOT NULL DEFAULT '',
                Quantity INTEGER NOT NULL DEFAULT 0,
                UnitPrice REAL NOT NULL DEFAULT 0,
                TotalAmount REAL NOT NULL DEFAULT 0,
                SupplierName TEXT NOT NULL DEFAULT '',
                Reason TEXT NOT NULL DEFAULT '',
                RefundMethod TEXT NOT NULL DEFAULT '',
                ReturnDate TEXT NOT NULL DEFAULT '',
                Remarks TEXT NOT NULL DEFAULT ''
            );

            CREATE TABLE IF NOT EXISTS Stocks (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                ProductName TEXT NOT NULL,
                Category TEXT NOT NULL DEFAULT '',
                Quantity INTEGER NOT NULL DEFAULT 0,
                UnitPrice REAL NOT NULL DEFAULT 0,
                TotalValue REAL NOT NULL DEFAULT 0,
                SupplierName TEXT NOT NULL DEFAULT '',
                Location TEXT NOT NULL DEFAULT '',
                StockDate TEXT NOT NULL DEFAULT '',
                Status TEXT NOT NULL DEFAULT '',
                Remarks TEXT NOT NULL DEFAULT ''
            );

            CREATE TABLE IF NOT EXISTS Employees (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                EmployeeName TEXT NOT NULL,
                EmployeeId TEXT NOT NULL DEFAULT '',
                Department TEXT NOT NULL DEFAULT '',
                Designation TEXT NOT NULL DEFAULT '',
                Email TEXT NOT NULL DEFAULT '',
                Phone TEXT NOT NULL DEFAULT '',
                JoiningDate TEXT NOT NULL DEFAULT '',
                Salary REAL NOT NULL DEFAULT 0,
                Status TEXT NOT NULL DEFAULT '',
                Remarks TEXT NOT NULL DEFAULT ''
            );

            CREATE TABLE IF NOT EXISTS Payrolls (
                Id INTEGER PRIMARY KEY AUTOINCREMENT,
                EmployeeName TEXT NOT NULL,
                EmployeeId TEXT NOT NULL DEFAULT '',
                Department TEXT NOT NULL DEFAULT '',
                Month TEXT NOT NULL DEFAULT '',
                Year INTEGER NOT NULL DEFAULT 0,
                BasicSalary REAL NOT NULL DEFAULT 0,
                Hra REAL NOT NULL DEFAULT 0,
                Da REAL NOT NULL DEFAULT 0,
                OtherAllowances REAL NOT NULL DEFAULT 0,
                GrossSalary REAL NOT NULL DEFAULT 0,
                Pf REAL NOT NULL DEFAULT 0,
                Tax REAL NOT NULL DEFAULT 0,
                OtherDeductions REAL NOT NULL DEFAULT 0,
                TotalDeductions REAL NOT NULL DEFAULT 0,
                NetSalary REAL NOT NULL DEFAULT 0,
                PaymentDate TEXT NOT NULL DEFAULT '',
                PaymentMethod TEXT NOT NULL DEFAULT '',
                Status TEXT NOT NULL DEFAULT '',
                Remarks TEXT NOT NULL DEFAULT ''
            );
        ");

        SeedData(connection);
    }

    private void SeedData(SqliteConnection connection)
    {
        var userCount = connection.ExecuteScalar<int>("SELECT COUNT(*) FROM Users");
        if (userCount > 0) return;

        connection.Execute(@"
            INSERT INTO Users (Username, Password, Role, FullName, Email) VALUES
            ('admin', 'admin123', 'admin', 'Administrator', 'admin@srushti.com'),
            ('user', 'user123', 'user', 'Normal User', 'user@srushti.com');
        ");

        connection.Execute(@"
            INSERT INTO Employees (EmployeeName, EmployeeId, Department, Designation, Email, Phone, JoiningDate, Salary, Status, Remarks) VALUES
            ('Rahul Sharma', 'EMP001', 'Engineering', 'Senior Developer', 'rahul@srushti.com', '9876543210', '2023-01-15', 85000, 'Active', 'Full stack developer'),
            ('Priya Patel', 'EMP002', 'HR', 'HR Manager', 'priya@srushti.com', '9876543211', '2022-06-01', 75000, 'Active', 'Handles recruitment'),
            ('Amit Kumar', 'EMP003', 'Finance', 'Accountant', 'amit@srushti.com', '9876543212', '2023-03-20', 65000, 'Active', 'Financial reporting'),
            ('Sneha Reddy', 'EMP004', 'Marketing', 'Marketing Lead', 'sneha@srushti.com', '9876543213', '2022-11-10', 70000, 'On Leave', 'Maternity leave');
        ");

        connection.Execute(@"
            INSERT INTO Payrolls (EmployeeName, EmployeeId, Department, Month, Year, BasicSalary, Hra, Da, OtherAllowances, GrossSalary, Pf, Tax, OtherDeductions, TotalDeductions, NetSalary, PaymentDate, PaymentMethod, Status, Remarks) VALUES
            ('Rahul Sharma', 'EMP001', 'Engineering', 'January', 2024, 49300, 20400, 10200, 5100, 85000, 5916, 8500, 0, 14416, 70584, '2024-01-31', 'Bank Transfer', 'Paid', 'January salary'),
            ('Priya Patel', 'EMP002', 'HR', 'January', 2024, 43500, 18000, 9000, 4500, 75000, 5220, 7500, 0, 12720, 62280, '2024-01-31', 'Bank Transfer', 'Paid', 'January salary'),
            ('Amit Kumar', 'EMP003', 'Finance', 'January', 2024, 37700, 15600, 7800, 3900, 65000, 4524, 6500, 0, 11024, 53976, '2024-01-31', 'Bank Transfer', 'Paid', 'January salary');
        ");

        connection.Execute(@"
            INSERT INTO Sales (ProductName, Category, Quantity, UnitPrice, TotalAmount, CustomerName, PaymentMethod, SalesDate, Remarks) VALUES
            ('Laptop Pro X1', 'Electronics', 2, 75000, 150000, 'Tech Corp', 'Credit Card', '2024-01-15', 'Bulk order'),
            ('Office Chair Ergonomic', 'Furniture', 5, 12000, 60000, 'StartUp Inc', 'UPI', '2024-01-18', 'Office setup'),
            ('Wireless Mouse Pack', 'Electronics', 10, 1500, 15000, 'Digital Solutions', 'Cash', '2024-01-20', 'Accessories order');
        ");

        connection.Execute(@"
            INSERT INTO Purchases (ProductName, Category, Quantity, UnitPrice, TotalAmount, SupplierName, PaymentMethod, PurchaseDate, Remarks) VALUES
            ('Raw Material A', 'Raw Materials', 100, 500, 50000, 'Supplier Corp', 'Bank Transfer', '2024-01-10', 'Monthly stock'),
            ('Packaging Boxes', 'Packaging', 500, 50, 25000, 'Pack Solutions', 'Credit Card', '2024-01-12', 'Bulk purchase'),
            ('Office Supplies', 'Stationery', 50, 200, 10000, 'Office Mart', 'UPI', '2024-01-14', 'Monthly supplies');
        ");

        connection.Execute(@"
            INSERT INTO SalesReturns (ProductName, Category, Quantity, UnitPrice, TotalAmount, CustomerName, Reason, RefundMethod, ReturnDate, Remarks) VALUES
            ('Laptop Pro X1', 'Electronics', 1, 75000, 75000, 'Tech Corp', 'Defective', 'Credit Card', '2024-01-25', 'Screen issue'),
            ('Wireless Mouse Pack', 'Electronics', 2, 1500, 3000, 'Digital Solutions', 'Wrong Item', 'Cash', '2024-01-22', 'Wrong model sent');
        ");

        connection.Execute(@"
            INSERT INTO PurchaseReturns (ProductName, Category, Quantity, UnitPrice, TotalAmount, SupplierName, Reason, RefundMethod, ReturnDate, Remarks) VALUES
            ('Raw Material A', 'Raw Materials', 10, 500, 5000, 'Supplier Corp', 'Damaged', 'Bank Transfer', '2024-01-15', 'Damaged in transit');
        ");

        connection.Execute(@"
            INSERT INTO Stocks (ProductName, Category, Quantity, UnitPrice, TotalValue, SupplierName, Location, StockDate, Status, Remarks) VALUES
            ('Laptop Pro X1', 'Electronics', 50, 75000, 3750000, 'Dell India', 'Warehouse A', '2024-01-05', 'In Stock', 'Main inventory'),
            ('Office Chair Ergonomic', 'Furniture', 100, 12000, 1200000, 'Furniture Hub', 'Warehouse B', '2024-01-08', 'In Stock', 'New shipment'),
            ('Wireless Mouse', 'Electronics', 200, 1500, 300000, 'Logitech India', 'Warehouse A', '2024-01-10', 'In Stock', 'Accessories'),
            ('Printer Ink Cartridge', 'Stationery', 30, 2500, 75000, 'HP India', 'Warehouse C', '2024-01-12', 'Low Stock', 'Reorder needed');
        ");
    }
}
