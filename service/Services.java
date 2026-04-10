package service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

import com.generation.entities.Appuntamenti;
import com.generation.entities.Patient;

import context.Context;
import repo.DBcacheAppuntamenti;
import repo.patientCache;

public class Services
{
	private static patientCache patientcache = Context.getDependency(patientCache.class);
	private static Scanner scanner = Context.getDependency(Scanner.class);
	private static DBcacheAppuntamenti cacheappuntamenti = Context.getDependency(DBcacheAppuntamenti.class);

	public static List<Patient> NameSearch()
	{
		System.out.print("Inserire il nome: ");
		String name = scanner.nextLine();
		return patientcache.findByName(name);
	}

	public static List<Appuntamenti> AppuntamentoOggi()
	{
		return cacheappuntamenti.getAppuntamentiOggi();
	}

	
	public static List<LocalDateTime> shownext()
	{
		List<Appuntamenti> appuntamentinext = cacheappuntamenti.findByDateRange(LocalDate.now().atStartOfDay(),
				LocalDate.now().plusWeeks(2).atTime(LocalTime.MAX));

		Map<LocalDate, List<LocalTime>> slotsByDate = appuntamentinext.stream().collect(
				Collectors.groupingBy(Appuntamenti::date, Collectors.mapping(Appuntamenti::hour, Collectors.toList())));
		LocalTime[] hours = { LocalTime.of(9, 0), 
				LocalTime.of(10, 0), 
				LocalTime.of(11, 0), 
				LocalTime.of(12, 0),
				LocalTime.of(14, 0), 
				LocalTime.of(15, 0), 
				LocalTime.of(16, 0), 
				LocalTime.of(17, 0) };

		List<LocalDateTime> datetime = new ArrayList<LocalDateTime>();
		for (LocalDate key : slotsByDate.keySet())
		{
			for (LocalTime hour : hours)
			{
				if (!slotsByDate.get(key).contains(hour))
				{
					datetime.add(LocalDateTime.of(key, hour));
				}

			}
		}

		Collections.sort(datetime);
		return datetime;
	}
	
	public static void insertAppuntamento(int id,Patient patient,LocalDate date, LocalTime hour) 
	{
		Appuntamenti appuntamento = new Appuntamenti(id,patient,date,hour);
		cacheappuntamenti.save(appuntamento);
	}
	
}
