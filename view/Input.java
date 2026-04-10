package view;

import java.time.LocalDate;
import java.util.Scanner;
import java.util.regex.Pattern;

import com.generation.entities.Patient;


public class Input
{
	Scanner scanner;
	public Input(Scanner scanner) {
		this.scanner = scanner;
	}


	public Patient askpatientinfo()
	{
		System.out.print("Inserire SSN: ");
		String ssn = scanner.next();
		System.out.print("Inserire il nome: ");
		String name = scanner.next();
		System.out.print("Inserire la data di nascita: ");
		LocalDate dob = askDate(); 
		long number = askNumber();
		return new Patient(ssn, name, dob, number);
	}

	public LocalDate askDate()
	{
		while (true)
		{
			try
			{
				return LocalDate.parse(scanner.next().trim());
			} catch (Exception e)
			{
				System.out.println("Invalid format. Use yyyy-MM-dd");
			}
		}
	}

	public long askNumber()
	{

		final Pattern ITPHONEPATTERN = Pattern.compile("^\\+39[0-9]{9,10}$");
		while (true)
		{
			System.out.print("Inserire il numero: ");
			String input = scanner.next().trim();
			if (ITPHONEPATTERN.matcher(input).matches())
			{
//				dovrei usare un long
				return Long.parseLong(input.substring(3));
			} else
			{
				System.out.println("Numero non valido.");
			}
		}

	}

	public void viewMenu() {
		System.out.println("Scegli servizi aggiuntivi (0 per finire):");
        System.out.println("1 - Blood test");
        System.out.println("2 - Home service");
        System.out.println("3 - Priority");
        System.out.println("4 - Insurance");
        System.out.print("Scelta: ");
	}
}
