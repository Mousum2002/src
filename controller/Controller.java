package controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.generation.entities.Appuntamenti;
import com.generation.entities.HealthServiceLog;
import com.generation.entities.Patient;

import context.Context;
import deco.BloodtestDeco;
import deco.HealthServiceDeco;
import deco.Showfee;
import deco.homeService;
import deco.insurance;
import deco.priority;
import repo.DBcacheAppuntamenti;
import repo.DBpatient;
import repo.LogDB;
import service.Services;
import view.Input;

public class Controller
{
	Scanner scanner = Context.getDependency(Scanner.class);
	Input input = Context.getDependency(Input.class);
	DBcacheAppuntamenti dbappuntamenti = Context.getDependency(DBcacheAppuntamenti.class);
	LogDB logdb = Context.getDependency(LogDB.class);
	DBpatient dbpatient = Context.getDependency(DBpatient.class);
	public void insertnewappointment()
	{

		System.out.println("Inserire l'id ");
		int id = scanner.nextInt();
		scanner.nextLine();
		Patient p = input.askpatientinfo();
		dbpatient.save(p);
		List<String> serviceList = askservice();
		HealthServiceDeco base = new Showfee();
		base = serviceList.contains("bloodtest") ? new BloodtestDeco(base) : base;
		base = serviceList.contains("homeservice") ? new homeService(base, 20) : base;
		base = serviceList.contains("priority") ? new priority(base, 1.3) : base;
		base = serviceList.contains("insurance") ? new insurance(base, 0.2) : base;
		LocalDateTime time = slot();
		Appuntamenti appuntamento = new Appuntamenti(id, p, time.toLocalDate(), time.toLocalTime());
		dbappuntamenti.save(appuntamento);
		HealthServiceLog log = new HealthServiceLog(base.getDescription(), p, base.getCost(), LocalDateTime.now(),
				appuntamento);
		System.out.print(log.price());
		logdb.logSale(log);
		logdb.shutdown();

	}

	private List<String> askservice()
	{
		int cmd;
		List<String> serviceList = new ArrayList<>();

		do
		{
			input.viewMenu();
			cmd = scanner.nextInt();
			switch (cmd)
			{
			case 1 ->
			{
				serviceList.add("bloodtest");
				System.out.println("Aggiunto: bloodtest");
			}
			case 2 ->
			{
				serviceList.add("homeservice");
				System.out.println("Aggiunto: homeservice");
			}
			case 3 ->
			{
				serviceList.add("priority");
				System.out.println("Aggiunto: priority");
			}
			case 4 ->
			{
				serviceList.add("insurance");
				System.out.println("Aggiunto: insurance");
			}
			case 0 -> System.out.println("Fine selezione servizi.");
			default -> System.out.println("Comando non valido.");
			}
		} while (cmd != 0);
		return serviceList;
	}

	private LocalDateTime slot()
	{

		int cmd;
		List<LocalDateTime> nextslot = Services.shownext();
		if (nextslot == null || nextslot.isEmpty())
		{
			return LocalDateTime.now().plusHours(1);

		}
		LocalDateTime nextprop = nextslot.get(0);
		System.out.println("Appuntamento disponibile a: " + nextprop + " conferma? (0/1)");
		cmd = scanner.nextInt();
		scanner.nextLine();
		if (cmd == 1)
		{
			return nextprop;
		} else
		{
			System.out.println("Prossime date disponibili: ");

			for (int i = 0; i < nextslot.size(); i++)
			{
				System.out.println((i + 1) + ": " + nextslot.get(i));
			}

			int choice;
			do
			{
				System.out.print("Seleziona numero appuntamento (1-" + nextslot.size() + "): ");
				choice = scanner.nextInt();
				scanner.nextLine();
			} while (choice < 1 || choice > nextslot.size());

			return nextslot.get(choice - 1);
		}

	}
}
