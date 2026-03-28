using System.Data;
using Microsoft.Data.Sqlite;

namespace IkkulathFashions.API.Helpers;

public interface IDbContext
{
    IDbConnection CreateConnection();
}

public class DapperDbContext : IDbContext
{
    private readonly string _connectionString;

    public DapperDbContext(IConfiguration configuration)
    {
        _connectionString = configuration.GetConnectionString("DefaultConnection")
            ?? "Data Source=IkkulathFashions.db";
    }

    public IDbConnection CreateConnection()
    {
        return new SqliteConnection(_connectionString);
    }
}
