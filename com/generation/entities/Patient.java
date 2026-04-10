package com.generation.entities;

import java.time.LocalDate;
import java.time.Period;
import java.util.regex.Pattern;

public record Patient(String SSN, String name, LocalDate dob, long number)
{
	public Patient
	{
		final String patternString = "^[A-Z]{6}[0-9]{2}[A-Z]{1}[0-9]{2}[A-Z][0-9]{3}[A-Z]$";
		if (!Pattern.matches(patternString, SSN))
		{
			throw new IllegalArgumentException("CF non valido");
		}
	}

	public int age()
	{
		if (dob == null)
		{
			throw new IllegalStateException("dob is null");
		}
		return Period.between(dob, LocalDate.now()).getYears();
	}

}
