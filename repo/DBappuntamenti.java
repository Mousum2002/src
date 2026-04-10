package repo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import com.generation.entities.Appuntamenti;
import com.generation.entities.Patient;

public class DBappuntamenti implements AppuntamentiRepository
{

	 Connection conn ;
	 patientCache patientcache;

	public DBappuntamenti(Connection conn, patientCache patientcache) {
		this.conn = conn;
		this.patientcache = patientcache;
	}
	@Override
	public Appuntamenti findById(int id)
	{
		String sql = "SELECT * FROM appuntamenti WHERE id = ?";
		try (PreparedStatement df = conn.prepareStatement(sql))
		{
			df.setInt(1, id);
			try (ResultSet set = df.executeQuery();)
			{
				if (set.next())
				{
					return new Appuntamenti(id, patientcache.findBySSN(set.getString("patientssn")),
							set.getDate("date").toLocalDate(), set.getTime("ora").toLocalTime());
				}

			}
		} catch (SQLException e)
		{

			e.printStackTrace();
		}
		return null;
	}

	@Override
	public void save(Appuntamenti app)
	{

		String sql = "INSERT INTO appuntamenti (id,patientssn, date, ora) VALUES (?, ?, ?,?) "
				+ "ON CONFLICT (id) DO UPDATE SET patientssn = ?, date = ?, ora = ?";
		try (PreparedStatement stmt = conn.prepareStatement(sql))
		{
			stmt.setInt(1, app.id());
			stmt.setString(2, app.patient().SSN()); // Assume patient.ssn()
			stmt.setObject(3, app.date());
			stmt.setObject(4, app.hour());
			stmt.setString(5, app.patient().SSN());
			stmt.setObject(6, app.date());
			stmt.setObject(7, app.hour());
			stmt.executeUpdate();
		} catch (SQLException e)
		{
			e.printStackTrace();
		}
	}

	@Override
	public void delete(int id)
	{
		String sql = "DELETE FROM appuntamenti WHERE id = ?";
		try (PreparedStatement stmt = conn.prepareStatement(sql))
		{
			stmt.setInt(1, id);
			stmt.executeUpdate();
		} catch (SQLException e)
		{
			e.printStackTrace();
		}

	}

	@Override
	public List<Appuntamenti> findAll()
	{
		List<Appuntamenti> apps = new ArrayList<>();
		String sql = "SELECT * FROM appuntamenti";
		try (PreparedStatement stmt = conn.prepareStatement(sql); ResultSet set = stmt.executeQuery())
		{
			while (set.next())
			{
				Patient patient = patientcache.findBySSN(set.getString("patientssn"));
				if (patient != null)
				{
					apps.add(new Appuntamenti(set.getInt("id"), patient, set.getObject("date", LocalDate.class),
							set.getObject("ora", LocalTime.class)));
				}
			}
		} catch (SQLException e)
		{
			e.printStackTrace();
		}
		return apps;
	}

	@Override
	public List<Appuntamenti> findByPatientSSN(String patientSSN)
	{
		List<Appuntamenti> apps = new ArrayList<>();
		String sql = "SELECT * FROM appuntamenti WHERE patientssn = ?";
		try (PreparedStatement stmt = conn.prepareStatement(sql))
		{
			stmt.setString(1, patientSSN);
			try (ResultSet set = stmt.executeQuery())
			{
				while (set.next())
				{
					Patient patient = patientcache.findBySSN(patientSSN);
					if (patient != null)
					{
						apps.add(new Appuntamenti(set.getInt("id"), patient, set.getObject("date", LocalDate.class),
								set.getObject("ora", LocalTime.class)));
					}
				}
			}
		} catch (SQLException e)
		{
			e.printStackTrace();
		}
		return apps;
	}

	@Override
	public List<Appuntamenti> findByDateRange(LocalDateTime start, LocalDateTime end)
	{
		List<Appuntamenti> apps = new ArrayList<>();
		String sql = "SELECT * FROM appuntamenti " +
	             "WHERE (date::timestamp + ora) >= ? " +
	             "AND   (date::timestamp + ora) <= ?";

		try (PreparedStatement stmt = conn.prepareStatement(sql))
		{
			stmt.setObject(1, start);
			stmt.setObject(2, end);
			try (ResultSet set = stmt.executeQuery())
			{
				while (set.next())
				{
					Patient patient = patientcache.findBySSN(set.getString("patientssn"));
					if (patient != null)
					{
						apps.add(new Appuntamenti(set.getInt("id"), patient, set.getObject("date", LocalDate.class),
								set.getObject("ora", LocalTime.class)));
					}
				}
			}
		} catch (SQLException e)
		{
			e.printStackTrace();
		}
		return apps;
	}

}
