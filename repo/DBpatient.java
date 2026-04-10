package repo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.generation.entities.Patient;

public class DBpatient implements PatientRepository
{
	Connection conn;

	public DBpatient(Connection conn) {
		this.conn = conn;
	}
	@Override
	public Patient findBySSN(String SSN)
	{
		String sql = "SELECT * FROM patients WHERE SSN = ?";
		try (PreparedStatement df = conn.prepareStatement(sql))
		{
			df.setString(1, SSN);
			try (ResultSet set = df.executeQuery();)
			{
				if (set.next())
				{
					return new Patient(set.getString("SSN"), set.getString("name"), set.getDate("dob").toLocalDate(),
							set.getLong("number"));
				}
			}

		} catch (SQLException e)
		{

			e.printStackTrace();
		}
		return null;

	}

	@Override
	public void save(Patient patient)
	{

		String sql = "INSERT INTO patients (SSN, name, dob, number) VALUES (?, ?, ?, ?) "
				+ "ON CONFLICT (SSN) DO UPDATE SET name = ?, dob = ?, number = ?";

		try (PreparedStatement stmt = conn.prepareStatement(sql))
		{
			stmt.setString(1, patient.SSN());
			stmt.setString(2, patient.name());
			stmt.setObject(3, patient.dob());
			stmt.setLong(4, patient.number());
			stmt.setString(5, patient.name());
			stmt.setObject(6, patient.dob());
			stmt.setLong(7, patient.number());
			stmt.executeUpdate();

		} catch (SQLException e)
		{
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	@Override
	public void delete(String SSN)
	{
		String sql = "DELETE FROM patients WHERE SSN = ?";
		try (PreparedStatement stmt = conn.prepareStatement(sql))
		{
			stmt.setString(1, SSN);
			stmt.executeUpdate();
		} catch (SQLException e)
		{
			e.printStackTrace();
		}
	}

	@Override
	public List<Patient> findAll()
	{
		List<Patient> patients = new ArrayList<>();
		String sql = "SELECT * FROM patients";
		try (PreparedStatement stmt = conn.prepareStatement(sql); ResultSet set = stmt.executeQuery())
		{
			while (set.next())
			{
				patients.add(new Patient(set.getString("SSN"), set.getString("name"), set.getDate("dob").toLocalDate(),
						set.getLong("number")));
			}
		} catch (SQLException e)
		{
			e.printStackTrace();
		}
		return patients;
	}

	@Override
	public List<Patient> findByName(String name)
	{
		List<Patient> patients = new ArrayList<>();
		String sql = "SELECT * FROM patients WHERE LOWER(name) LIKE LOWER(?)";
		try (PreparedStatement stmt = conn.prepareStatement(sql))
		{
			stmt.setString(1, "%" + name + "%");
			try (ResultSet set = stmt.executeQuery())
			{
				while (set.next())
				{
					patients.add(new Patient(set.getString("SSN"), set.getString("name"),
							set.getDate("dob").toLocalDate(), set.getInt("number")));
				}
			}
		} catch (SQLException e)
		{
			e.printStackTrace();
		}
		return patients;
	}

}
