using IkkulathFashions.API.DTOs;

namespace IkkulathFashions.API.Services.Interfaces;

public interface IDashboardService
{
    Task<DashboardDTO> GetDashboardAsync();
}
