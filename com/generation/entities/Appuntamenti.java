package com.generation.entities;

import java.time.LocalDate;
import java.time.LocalTime;

public record Appuntamenti(int id,Patient patient, LocalDate date, LocalTime hour)
{
}
