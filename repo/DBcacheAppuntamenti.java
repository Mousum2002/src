package repo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.generation.entities.Appuntamenti;

public class DBcacheAppuntamenti implements AppuntamentiRepository
{
	private AppuntamentiRepository delegate;
	private List<Appuntamenti> appuntamentiOggi;

	
	public DBcacheAppuntamenti(AppuntamentiRepository delegate,List<Appuntamenti> appuntamentiOggi)
	{
		this.delegate = delegate;
		this.appuntamentiOggi = appuntamentiOggi;
	}
	
	public  List<Appuntamenti> getAppuntamentiOggi() {
		return appuntamentiOggi;
	}

	@Override
	public Appuntamenti findById(int id)
	{
		return appuntamentiOggi.stream().filter(a -> a.id() == id).findFirst().orElseGet(() -> {
			Appuntamenti app = delegate.findById(id);
			if (app != null)
			{
				appuntamentiOggi.add(app);
			}
			return app;
		});
	}

	@Override
	public void save(Appuntamenti app)
	{
		appuntamentiOggi.add(app);
		delegate.save(app);
	}

	@Override
	public void delete(int id)
	{
		delegate.delete(id);
		appuntamentiOggi.removeIf(a -> a.id() == id);
	}

	@Override
	public List<Appuntamenti> findAll()
	{
		return delegate.findAll();
	}

	@Override
	public List<Appuntamenti> findByPatientSSN(String patientSSN)
	{
		List<Appuntamenti> appoggi = appuntamentiOggi.stream()
				.filter(a -> a.patient().SSN().equalsIgnoreCase(patientSSN)).collect(Collectors.toList());
		if (appoggi != null)
		{
			return appoggi;
		} else
		{
			return delegate.findByPatientSSN(patientSSN);
		}
	}

	@Override
	public List<Appuntamenti> findByDateRange(LocalDateTime start, LocalDateTime end)
	{
		return delegate.findByDateRange(start, end);
	}

}
