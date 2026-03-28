namespace IkkulathFashions.API.Models;

public class Employee
{
    public int Id { get; set; }
    public string Name { get; set; } = string.Empty;
    public string? Phone { get; set; }
    public string? Email { get; set; }
    public string? Address { get; set; }
    public string? Designation { get; set; }
    public decimal BasicSalary { get; set; }
    public DateTime JoinDate { get; set; }
    public bool IsActive { get; set; } = true;
}
