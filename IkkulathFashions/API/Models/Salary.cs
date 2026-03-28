namespace IkkulathFashions.API.Models;

public class Salary
{
    public int Id { get; set; }
    public int EmployeeId { get; set; }
    public string? EmployeeName { get; set; }
    public string? Designation { get; set; }
    public int Month { get; set; }
    public int Year { get; set; }
    public decimal BasicSalary { get; set; }
    public decimal Allowances { get; set; }
    public decimal Deductions { get; set; }
    public decimal NetSalary { get; set; }
    public DateTime PaidDate { get; set; }
    public string Status { get; set; } = "Pending"; // Pending, Paid
    public string? Notes { get; set; }
}
