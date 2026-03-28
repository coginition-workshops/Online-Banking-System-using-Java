namespace IkkulathFashions.API.DTOs;

public class CreateSalaryRequest
{
    public int EmployeeId { get; set; }
    public int Month { get; set; }
    public int Year { get; set; }
    public decimal Allowances { get; set; }
    public decimal Deductions { get; set; }
    public string? Notes { get; set; }
}

public class ProcessSalaryRequest
{
    public int SalaryId { get; set; }
}
