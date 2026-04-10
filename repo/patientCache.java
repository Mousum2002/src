package repo;

import java.util.List;
import java.util.stream.Collectors;

import com.generation.entities.Patient;

public class patientCache implements PatientRepository
{

	private PatientRepository delegate;

	private List<Patient> patientcache;

	public patientCache(PatientRepository del, List<Patient> patientcache)
	{
		this.delegate = del;
		this.patientcache = patientcache;
	}

	@Override
	public Patient findBySSN(String SSN)
	{
		return patientcache.stream().filter(a -> a.SSN().equalsIgnoreCase(SSN)).findFirst().orElseGet(() -> {
			Patient pen = delegate.findBySSN(SSN);
			if (pen != null)
			{
				patientcache.add(pen);
			}
			return pen;
		});
	}

	@Override
	public void save(Patient patient)
	{
		patientcache.add(patient);
		delegate.save(patient);
	}

	@Override
	public void delete(String SSN)
	{
		delegate.delete(SSN);
		patientcache.removeIf(p -> p.SSN().equalsIgnoreCase(SSN));
	}

	@Override
	public List<Patient> findAll()
	{

		return delegate.findAll();
	}

	@Override
	public List<Patient> findByName(String name)
	{
		return findAll().stream().filter(a -> a.name().contains(name)).collect(Collectors.toList());
	}

}
