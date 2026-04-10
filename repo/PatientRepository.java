package repo;

import java.util.List;

import com.generation.entities.Patient;

public interface PatientRepository
{

	Patient findBySSN(String SSN);
    void save(Patient patient);
    void delete(String SSN);
    List<Patient> findAll();
    List<Patient> findByName(String name);
}
