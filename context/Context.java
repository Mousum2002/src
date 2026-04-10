package context;

import java.sql.Connection;
import java.sql.DriverManager;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import repo.DBappuntamenti;
import repo.DBcacheAppuntamenti;
import repo.DBpatient;
import repo.LogDB;
import repo.patientCache;
import view.Input;

public class Context
{

	private final List<Object> dependencies = new ArrayList<Object>();

	private Context()
	{
		try
		{
			String URL1 = "jdbc:postgresql://localhost:5432/clinic";
			String USER2 = "mousum";
			String PASSWORD3 = "";
			Connection conn = DriverManager.getConnection(URL1, USER2, PASSWORD3);
			Scanner scanner = new Scanner(System.in);
			DBpatient dbpatient = new DBpatient(conn);
			patientCache patientcache = new patientCache(dbpatient, dbpatient.findAll());
			DBappuntamenti dbappuntamenti = new DBappuntamenti(conn, patientcache);
			DBcacheAppuntamenti dbcahceapp = new DBcacheAppuntamenti(dbappuntamenti, dbappuntamenti
					.findByDateRange(LocalDate.now().atStartOfDay(), LocalDate.now().atTime(LocalTime.MAX)));

			dependencies.add(dbpatient);
			dependencies.add(dbcahceapp);
			dependencies.add(scanner);
			dependencies.add(conn);
			dependencies.add(patientcache);
			dependencies.add(new Input(scanner));
			dependencies.add(new LogDB(conn));

		} catch (Exception e)
		{
			e.printStackTrace();
			System.err.println(e.getMessage());
		}
	}

	private static class ContextHolder
	{
		private static Context INSTANCE = new Context();
	}

	public static Context getInstance()
	{ return ContextHolder.INSTANCE; }

	public static <T> T getDependency(Class<T> a)
	{
		Context ctx = ContextHolder.INSTANCE;
		for (Object o : ctx.dependencies)
		{
			if (a.isInstance(o))
			{
				return a.cast(o);
			}
		}
		return null;
	}

}
