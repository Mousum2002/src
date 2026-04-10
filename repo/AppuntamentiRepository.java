package repo;

import java.time.LocalDateTime;
import java.util.List;

import com.generation.entities.Appuntamenti;

public interface AppuntamentiRepository
{
	Appuntamenti findById(int id);

	void save(Appuntamenti app);

	void delete(int id);

	List<Appuntamenti> findAll();

	List<Appuntamenti> findByPatientSSN(String patientSSN);

	List<Appuntamenti> findByDateRange(LocalDateTime start, LocalDateTime end);

}
