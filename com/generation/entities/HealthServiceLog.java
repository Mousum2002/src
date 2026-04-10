package com.generation.entities;

import java.time.LocalDateTime;

public record HealthServiceLog(String description,Patient patient,double price,LocalDateTime transactionDate, Appuntamenti appuntamento)
{

}
