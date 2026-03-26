-- Database Schema for SrushtiAPI
-- Run this script against your SQL Server database to create the required tables.

CREATE TABLE Sales (
    Id INT IDENTITY(1,1) PRIMARY KEY,
    ProductName NVARCHAR(200) NOT NULL,
    Quantity INT NOT NULL,
    UnitPrice DECIMAL(18,2) NOT NULL,
    TotalAmount DECIMAL(18,2) NOT NULL,
    CustomerName NVARCHAR(200) NOT NULL,
    SaleDate DATETIME NOT NULL
);

CREATE TABLE Purchases (
    Id INT IDENTITY(1,1) PRIMARY KEY,
    ProductName NVARCHAR(200) NOT NULL,
    Quantity INT NOT NULL,
    UnitPrice DECIMAL(18,2) NOT NULL,
    TotalAmount DECIMAL(18,2) NOT NULL,
    SupplierName NVARCHAR(200) NOT NULL,
    PurchaseDate DATETIME NOT NULL
);

CREATE TABLE Employees (
    Id INT IDENTITY(1,1) PRIMARY KEY,
    FirstName NVARCHAR(100) NOT NULL,
    LastName NVARCHAR(100) NOT NULL,
    Email NVARCHAR(200) NOT NULL,
    Phone NVARCHAR(20) NOT NULL,
    Department NVARCHAR(100) NOT NULL,
    Designation NVARCHAR(100) NOT NULL,
    Salary DECIMAL(18,2) NOT NULL,
    DateOfJoining DATETIME NOT NULL
);
